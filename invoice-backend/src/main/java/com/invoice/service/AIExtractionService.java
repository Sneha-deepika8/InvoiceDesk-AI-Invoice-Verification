
package com.invoice.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.invoice.dto.InvoiceData;
import com.invoice.exception.ApiException;

@Service
public class AIExtractionService {

    @Value("${app.ai.mode:mock}")
    private String mode;

    @Value("${app.ai.api-key:}")
    private String key;

    @Value("${app.ai.model:gpt-4o-mini}")
    private String model;

    @Value("${app.ai.base-url:https://api.openai.com/v1}")
    private String base;

    private final ObjectMapper mapper =
            new ObjectMapper().findAndRegisterModules();

    public InvoiceData extract(String text) {

        if (text == null || text.isBlank()) {
            throw new ApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "No readable text found in invoice."
            );
        }

        if ("openai".equalsIgnoreCase(mode)) {
            return callAI(text);
        }

        return mockParse(text);
    }

    private InvoiceData mockParse(String text) {

        InvoiceData d = new InvoiceData();

        String normalized = text
                .replace('\u00A0', ' ')
                .replace("\r", "\n");

        d.vendorName = find(normalized,
                "(?im)^\\s*(?:vendor(?:\\s*name)?|supplier(?:\\s*name)?)\\s*[:\\-]\\s*(.+)$");

        d.vendorAddress = find(normalized,
                "(?im)^\\s*(?:vendor\\s*address|supplier\\s*address)\\s*[:\\-]\\s*(.+)$");

        d.invoiceNumber = find(normalized,
                "(?im)^\\s*invoice\\s*(?:number|no\\.?|#)\\s*[:\\-]?\\s*([A-Z0-9\\-/]+)");

        d.invoiceDate = parseDate(find(normalized,
                "(?im)^\\s*invoice\\s*date\\s*[:\\-]?\\s*(.+)$"));

        d.dueDate = parseDate(find(normalized,
                "(?im)^\\s*due\\s*date\\s*[:\\-]?\\s*(.+)$"));

        d.currency = find(normalized,
                "(?im)^\\s*currency\\s*[:\\-]?\\s*(.+)$");

        if (d.currency == null && normalized.contains("₹")) {
            d.currency = "INR";
        }

        d.subtotal = parseAmount(find(normalized,
                "(?im)^\\s*subtotal\\s*[:\\-]?\\s*(?:₹|INR)?\\s*([\\d,]+(?:\\.\\d{1,2})?)"));

        d.taxAmount = parseAmount(find(normalized,
        "(?im)^\\s*(?:(?:GST|IGST|CGST|SGST|VAT|tax(?:\\s*amount)?)"
        + "(?:\\s*\\([^\\n]*?\\))?)\\s*[:\\-]?\\s*(?:₹|INR)?\\s*([\\d,]+(?:\\.\\d{1,2})?)\\s*$"));


        d.totalAmount = parseAmount(find(normalized,
                "(?im)^\\s*(?:grand\\s*total|total\\s*amount|total)\\s*[:\\-]?\\s*(?:₹|INR)?\\s*([\\d,]+(?:\\.\\d{1,2})?)"));

        d.items = parseItems(normalized);

        if (d.vendorName == null
                && d.invoiceNumber == null
                && d.totalAmount == null
                && (d.items == null || d.items.isEmpty())) {

            throw new ApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Invoice text was read, but no supported invoice fields were recognized. Check PDF text and invoice format."
            );
        }

        return d;
    }

    private List<InvoiceData.ItemData> parseItems(String text) {

        List<InvoiceData.ItemData> result = new ArrayList<>();

        Pattern pattern = Pattern.compile(
                "(?im)^\\s*(.+?)\\s+\\d+(?:\\.\\d+)?\\s+(?:₹\\s*)?[\\d,]+(?:\\.\\d{1,2})?\\s+(?:₹\\s*)?[\\d,]+(?:\\.\\d{1,2})?\\s*$"
        );

        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {

            String line = matcher.group().trim();

            Pattern row = Pattern.compile(
                    "^(.+?)\\s+(\\d+(?:\\.\\d+)?)\\s+(?:₹\\s*)?([\\d,]+(?:\\.\\d{1,2})?)\\s+(?:₹\\s*)?([\\d,]+(?:\\.\\d{1,2})?)$"
            );

            Matcher rowMatcher = row.matcher(line);

            if (!rowMatcher.matches()) {
                continue;
            }

            try {
                InvoiceData.ItemData item = new InvoiceData.ItemData();

                item.description = rowMatcher.group(1).trim();
                item.quantity = new BigDecimal(rowMatcher.group(2));
                item.unitPrice = parseAmount(rowMatcher.group(3));
                item.lineTotal = parseAmount(rowMatcher.group(4));

                item.taxPercentage = BigDecimal.ZERO;

                result.add(item);

            } catch (Exception ignored) {
                // Ignore malformed item rows.
            }
        }

        return result;
    }

    private String find(String text, String regex) {

        Matcher matcher = Pattern.compile(regex).matcher(text);

        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return null;
    }

    private LocalDate parseDate(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        String cleaned = value.trim();

        List<DateTimeFormatter> formats = List.of(
                DateTimeFormatter.ISO_LOCAL_DATE,
                DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH),
                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                DateTimeFormatter.ofPattern("dd-MM-yyyy"),
                DateTimeFormatter.ofPattern("MM/dd/yyyy"),
                DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
        );

        for (DateTimeFormatter formatter : formats) {
            try {
                return LocalDate.parse(cleaned, formatter);
            } catch (DateTimeParseException ignored) {
                // Try next format.
            }
        }

        return null;
    }

    private BigDecimal parseAmount(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return new BigDecimal(
                    value.replace(",", "").replaceAll("[^0-9.\\-]", "")
            );
        } catch (Exception e) {
            return null;
        }
    }

    private InvoiceData callAI(String text) {

        if (key == null || key.isBlank()) {
            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI_API_KEY is missing. Set AI_MODE=mock for local demo."
            );
        }

        try {

            String schema =
                    "{\"vendorName\":null,\"vendorAddress\":null,\"invoiceNumber\":null,\"invoiceDate\":null,\"dueDate\":null,\"currency\":null,\"subtotal\":null,\"taxAmount\":null,\"totalAmount\":null,\"items\":[{\"description\":null,\"quantity\":null,\"unitPrice\":null,\"taxPercentage\":null,\"lineTotal\":null}]}";

            String prompt =
                    "Extract invoice data from the text. Return ONLY JSON matching this shape: "
                    + schema
                    + ". Use null for missing values; never guess. Dates must be yyyy-MM-dd. Invoice text:\n"
                    + text;

            Map<String, Object> body = Map.of(
                    "model", model,
                    "temperature", 0,
                    "messages", List.of(
                            Map.of("role", "user", "content", prompt)
                    )
            );

            HttpRequest request = HttpRequest.newBuilder(
                            URI.create(base + "/chat/completions")
                    )
                    .header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            mapper.writeValueAsString(body)
                    ))
                    .build();

            HttpResponse<String> response =
                    HttpClient.newHttpClient().send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

            if (response.statusCode() < 200
                    || response.statusCode() >= 300) {
                throw new IOException(
                        "AI provider returned HTTP " + response.statusCode()
                );
            }

            JsonNode root = mapper.readTree(response.body());

            String content = root.path("choices")
                    .get(0).path("message").path("content").asText();

            content = content.replaceAll(
                    "(?s)^```json\\s*|```$", ""
            ).trim();

            return mapper.readValue(content, InvoiceData.class);

        } catch (Exception e) {

            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "AI extraction failed. Check provider configuration and retry. "
                            + e.getMessage()
            );
        }
    }
}
