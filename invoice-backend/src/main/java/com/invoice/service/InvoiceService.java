
package com.invoice.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.invoice.dto.InvoiceData;
import com.invoice.dto.UpdateInvoiceRequest;
import com.invoice.entity.Invoice;
import com.invoice.entity.InvoiceItem;
import com.invoice.entity.Vendor;
import com.invoice.entity.VerificationResult;
import com.invoice.exception.ApiException;
import com.invoice.repository.InvoiceRepository;
import com.invoice.repository.UserRepository;
import com.invoice.repository.VendorRepository;

@Service
public class InvoiceService {

    private final InvoiceRepository invoices;
    private final VendorRepository vendors;
    private final UserRepository users;
    private final OCRService ocr;
    private final AIExtractionService ai;
    private final VerificationService verification;
    private final AuditService audit;

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    private static final Lock uploadLock = new ReentrantLock();

    public InvoiceService(
            InvoiceRepository i,
            VendorRepository v,
            UserRepository u,
            OCRService o,
            AIExtractionService a,
            VerificationService ver,
            AuditService au) {

        invoices = i;
        vendors = v;
        users = u;
        ocr = o;
        ai = a;
        verification = ver;
        audit = au;
    }

    // Initialize lazy collections before returning an invoice.
    private Invoice prepareForResponse(Invoice invoice) {
        if (invoice != null) {
            Hibernate.initialize(invoice.getItems());
        }
        return invoice;
    }

    @Transactional
    public Invoice upload(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Choose a non-empty invoice file."
            );
        }

        String name = Optional.ofNullable(file.getOriginalFilename())
                .orElse("invoice")
                .replaceAll("[^a-zA-Z0-9._-]", "_");

        String ext = name.toLowerCase();

        if (!(ext.endsWith(".pdf")
                || ext.endsWith(".jpg")
                || ext.endsWith(".jpeg")
                || ext.endsWith(".png"))) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Only PDF, JPG and PNG files are accepted."
            );
        }

        try {
            Path dir = Path.of(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(dir);

            String stored = UUID.randomUUID() + "_" + name;

            Path target = dir.resolve(stored).normalize();

            if (!target.startsWith(dir)) {
                throw new IOException("Unsafe file path");
            }

            file.transferTo(target);

            Invoice invoice = new Invoice();

            invoice.setFileName(name);
            invoice.setFilePath(target.toString());
            invoice.setStatus("UPLOADED");
            invoice.setExtractionStatus("PENDING");

            invoice.setUploadedBy(
                    users.findAll().stream().findFirst().orElse(null)
            );

            Invoice saved = invoices.save(invoice);

            audit.record(
                    saved,
                    saved.getUploadedBy(),
                    "UPLOAD",
                    "Invoice document uploaded."
            );

            return prepareForResponse(saved);

        } catch (IOException e) {

            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not store uploaded file."
            );
        }
    }

    @Transactional
    public Invoice extract(Long id) {

        Invoice invoice = get(id);

        try {

            String fileName = invoice.getFileName().toLowerCase();

            String type = fileName.endsWith(".pdf")
                    ? "application/pdf"
                    : "image/" + (fileName.endsWith(".png") ? "png" : "jpeg");

            String text = ocr.read(
                    Path.of(invoice.getFilePath()),
                    type
            );

            InvoiceData data = ai.extract(text);

            apply(invoice, data);

            invoice.setExtractionStatus("COMPLETED");
            invoice.setStatus("EXTRACTED");
            invoice.touch();

            invoices.save(invoice);

            audit.record(
                    invoice,
                    invoice.getUploadedBy(),
                    "EXTRACTION",
                    "AI extraction completed."
            );

            return prepareForResponse(invoice);

        } catch (RuntimeException e) {

            invoice.setExtractionStatus("FAILED");
            invoices.save(invoice);

            throw e;
        }
    }

    private void apply(Invoice invoice, InvoiceData data) {

        if (data.vendorName != null && !data.vendorName.isBlank()) {

            String normalized = normalize(data.vendorName);

            Vendor vendor = vendors
                    .findFirstByNormalizedVendorName(normalized)
                    .orElseGet(Vendor::new);

            vendor.setVendorName(data.vendorName);
            vendor.setNormalizedVendorName(normalized);
            vendor.setVendorAddress(data.vendorAddress);

            invoice.setVendor(vendors.save(vendor));
        }

        invoice.setInvoiceNumber(data.invoiceNumber);
        invoice.setInvoiceDate(data.invoiceDate);
        invoice.setDueDate(data.dueDate);
        invoice.setCurrency(data.currency);
        invoice.setSubtotal(data.subtotal);
        invoice.setTaxAmount(data.taxAmount);
        invoice.setTotalAmount(data.totalAmount);

        invoice.clearItems();

        if (data.items != null) {

            for (InvoiceData.ItemData itemData : data.items) {

                InvoiceItem item = new InvoiceItem();

                item.setDescription(itemData.description);
                item.setQuantity(itemData.quantity);
                item.setUnitPrice(itemData.unitPrice);
                item.setTaxPercentage(itemData.taxPercentage);
                item.setLineTotal(itemData.lineTotal);

                invoice.addItem(item);
            }
        }
    }

    @Transactional
    public Invoice update(Long id, UpdateInvoiceRequest data) {

        Invoice invoice = get(id);

        if (data.vendorName != null && !data.vendorName.isBlank()) {

            String normalized = normalize(data.vendorName);

            Vendor vendor = vendors
                    .findFirstByNormalizedVendorName(normalized)
                    .orElseGet(Vendor::new);

            vendor.setVendorName(data.vendorName);
            vendor.setNormalizedVendorName(normalized);
            vendor.setVendorAddress(data.vendorAddress);

            invoice.setVendor(vendors.save(vendor));
        }

        invoice.setInvoiceNumber(data.invoiceNumber);
        invoice.setInvoiceDate(data.invoiceDate);
        invoice.setDueDate(data.dueDate);
        invoice.setCurrency(data.currency);
        invoice.setSubtotal(data.subtotal);
        invoice.setTaxAmount(data.taxAmount);
        invoice.setTotalAmount(data.totalAmount);

        invoice.clearItems();

        if (data.items != null) {

            for (InvoiceData.ItemData itemData : data.items) {

                InvoiceItem item = new InvoiceItem();

                item.setDescription(itemData.description);
                item.setQuantity(itemData.quantity);
                item.setUnitPrice(itemData.unitPrice);
                item.setTaxPercentage(itemData.taxPercentage);
                item.setLineTotal(itemData.lineTotal);

                invoice.addItem(item);
            }
        }

        invoice.touch();
        invoice.setStatus("PENDING_REVIEW");

        Invoice saved = invoices.save(invoice);

        audit.record(
                saved,
                saved.getUploadedBy(),
                "UPDATE",
                "Invoice fields updated by clerk."
        );

        return prepareForResponse(saved);
    }

    @Transactional
    public VerificationResult verify(Long id) {

        Invoice invoice = get(id);

        invoices.save(invoice);

        VerificationResult result = verification.verify(invoice);

        invoices.save(invoice);

        audit.record(
                invoice,
                invoice.getUploadedBy(),
                "VERIFY",
                "Invoice verification completed with risk "
                        + result.getRiskLevel()
        );

        return result;
    }

    @Transactional
    public Invoice approve(Long id) {

        Invoice invoice = get(id);

        if (invoice.isDuplicate()
                || "HIGH".equals(invoice.getRiskLevel())) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Approval blocked: resolve duplicate or serious verification issues first."
            );
        }

        if (!"LOW".equals(invoice.getRiskLevel())) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Run verification and resolve all issues before approval."
            );
        }

        invoice.setStatus("APPROVED");
        invoice.touch();

        invoices.save(invoice);

        audit.record(
                invoice,
                invoice.getUploadedBy(),
                "APPROVE",
                "Invoice manually approved. No payment was initiated."
        );

        return prepareForResponse(invoice);
    }

    @Transactional
    public Invoice reject(Long id) {

        Invoice invoice = get(id);

        invoice.setStatus("REJECTED");
        invoice.touch();

        invoices.save(invoice);

        audit.record(
                invoice,
                invoice.getUploadedBy(),
                "REJECT",
                "Invoice manually rejected."
        );

        return prepareForResponse(invoice);
    }

    @Transactional(readOnly = true)
    public Invoice get(Long id) {

        Invoice invoice = invoices.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Invoice not found."
                ));

        return prepareForResponse(invoice);
    }

    @Transactional(readOnly = true)
    public List<Invoice> all() {

        List<Invoice> result =
                invoices.findAllByOrderByCreatedAtDesc();

        result.forEach(this::prepareForResponse);

        return result;
    }

    @Transactional(readOnly = true)
    public Path file(Long id) {

        Invoice invoice = get(id);

        Path path = Path.of(invoice.getFilePath())
                .toAbsolutePath()
                .normalize();

        if (!Files.exists(path)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "Original invoice file is missing."
            );
        }

        return path;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> stats() {

        Map<String, Long> map = new LinkedHashMap<>();

        map.put("totalInvoices", invoices.count());

        map.put(
                "extractedInvoices",
                invoices.countByExtractionStatus("COMPLETED")
        );

        map.put(
                "pendingReview",
                invoices.countByStatus("PENDING_REVIEW")
        );

        map.put(
                "possibleDuplicates",
                invoices.countByDuplicateTrue()
        );

        map.put("approved", invoices.countByStatus("APPROVED"));

        map.put("rejected", invoices.countByStatus("REJECTED"));

        return map;
    }

    private String normalize(String value) {

        return value.toLowerCase()
                .replaceAll("[^a-z0-9]", "");
    }
}
