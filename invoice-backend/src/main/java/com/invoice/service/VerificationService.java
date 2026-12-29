
package com.invoice.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.invoice.entity.Invoice;
import com.invoice.entity.InvoiceItem;
import com.invoice.entity.VerificationResult;
import com.invoice.repository.VerificationResultRepository;

@Service
public class VerificationService {

    private final DuplicateDetectionService duplicates;
    private final VerificationResultRepository results;

    @Value("${app.verification-tolerance:0.02}")
    private BigDecimal tolerance;

    public VerificationService(
            DuplicateDetectionService d,
            VerificationResultRepository r) {

        this.duplicates = d;
        this.results = r;
    }

    public VerificationResult verify(Invoice i) {

        List<String> missing = new ArrayList<>();
        List<String> issues = new ArrayList<>();

        BigDecimal allowedTolerance = tolerance != null
                ? tolerance
                : new BigDecimal("0.02");

        if (i.getVendor() == null
                || blank(i.getVendor().getVendorName())) {

            missing.add("vendorName");
        }

        if (blank(i.getInvoiceNumber())) {
            missing.add("invoiceNumber");
        }

        if (i.getInvoiceDate() == null) {
            missing.add("invoiceDate");
        }

        if (i.getTotalAmount() == null) {
            missing.add("totalAmount");
        }

        boolean calc = true;

        if (i.getSubtotal() != null
                && i.getTaxAmount() != null
                && i.getTotalAmount() != null) {

            BigDecimal expected =
                    i.getSubtotal().add(i.getTaxAmount());

            if (expected.subtract(i.getTotalAmount())
                    .abs().compareTo(allowedTolerance) > 0) {

                calc = false;
                issues.add(
                        "Subtotal plus tax does not match total."
                );
            }

        } else {

            calc = false;
            issues.add(
                    "Not enough amount fields to verify subtotal plus tax."
            );
        }

        List<InvoiceItem> items = i.getItems() != null
                ? i.getItems()
                : Collections.emptyList();

        BigDecimal lineSum = items.stream()
                .map(InvoiceItem::getLineTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (!items.isEmpty()
                && items.stream().allMatch(
                        x -> x.getLineTotal() != null)
                && i.getSubtotal() != null
                && lineSum.subtract(i.getSubtotal())
                        .abs().compareTo(allowedTolerance) > 0) {

            calc = false;
            issues.add(
                    "Line item totals do not match subtotal."
            );
        }

        boolean duplicate = duplicates.isDuplicate(i);

        if (duplicate) {
            issues.add("Possible duplicate invoice detected.");
        }

        if (!missing.isEmpty()) {
            issues.add(
                    "Missing required fields: "
                    + String.join(", ", missing)
            );
        }

        String risk = duplicate
                ? "HIGH"
                : (!calc || !missing.isEmpty()
                        ? "NEEDS_REVIEW"
                        : "LOW");

        i.setDuplicate(duplicate);
        i.setRiskLevel(risk);
        i.setStatus("PENDING_REVIEW");

        VerificationResult v = new VerificationResult();

        v.setInvoice(i);
        v.setMissingFields(String.join(",", missing));
        v.setCalculationValid(calc);
        v.setDuplicateDetected(duplicate);

        v.setVerificationMessage(
                String.join(
                        " ",
                        issues.isEmpty()
                                ? List.of(
                                    "Automated checks found no issue. Human review is still required."
                                  )
                                : issues
                )
        );

        v.setRiskLevel(risk);

        return results.save(v);
    }

    private boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
