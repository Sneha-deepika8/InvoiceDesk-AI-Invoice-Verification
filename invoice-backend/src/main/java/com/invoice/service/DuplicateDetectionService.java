
package com.invoice.service;

import java.text.Normalizer;

import org.springframework.stereotype.Service;

import com.invoice.entity.Invoice;
import com.invoice.repository.InvoiceRepository;

@Service
public class DuplicateDetectionService {

    private final InvoiceRepository invoices;

    public DuplicateDetectionService(InvoiceRepository r) {
        this.invoices = r;
    }

    public boolean isDuplicate(Invoice candidate) {

        if (candidate.getInvoiceNumber() != null
                && candidate.getVendor() != null) {

            String normalized = normalize(
                    candidate.getVendor().getVendorName()
            );

            for (Invoice old : invoices.findByVendor_IdAndInvoiceNumberIgnoreCase(
                    candidate.getVendor().getId(),
                    candidate.getInvoiceNumber())) {

                if (!old.getId().equals(candidate.getId())) {
                    return true;
                }
            }

            for (Invoice old : invoices.findAll()) {

                if (!old.getId().equals(candidate.getId())
                        && old.getVendor() != null
                        && normalize(old.getVendor().getVendorName())
                                .equals(normalized)
                        && old.getInvoiceNumber() != null
                        && old.getInvoiceNumber().trim()
                                .equalsIgnoreCase(
                                        candidate.getInvoiceNumber().trim())) {

                    return true;
                }
            }
        }

        if (candidate.getInvoiceDate() != null
                && candidate.getTotalAmount() != null) {

            return invoices.findByInvoiceDateAndTotalAmount(
                    candidate.getInvoiceDate(),
                    candidate.getTotalAmount()
            ).stream().anyMatch(
                    x -> !x.getId().equals(candidate.getId())
            );
        }

        return false;
    }

    public String normalize(String s) {

        if (s == null) {
            return "";
        }

        return Normalizer.normalize(
                    s.replace("&", " and "),
                    Normalizer.Form.NFKD
                )
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9]", "");
    }
}
