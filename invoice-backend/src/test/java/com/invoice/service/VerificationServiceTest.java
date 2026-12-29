
package com.invoice.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.invoice.entity.Invoice;
import com.invoice.entity.Vendor;
import com.invoice.entity.VerificationResult;
import com.invoice.repository.VerificationResultRepository;

class VerificationServiceTest {

    @Test
    void detectsMissingInvoiceNumber() {

        DuplicateDetectionService duplicates =
                mock(DuplicateDetectionService.class);

        VerificationResultRepository repository =
                mock(VerificationResultRepository.class);

        when(duplicates.isDuplicate(any(Invoice.class)))
                .thenReturn(false);

        when(repository.save(any(VerificationResult.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VerificationService service =
                new VerificationService(duplicates, repository);

        Invoice invoice = new Invoice();

        Vendor vendor = new Vendor();
        vendor.setVendorName("City Supplies");

        invoice.setVendor(vendor);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setSubtotal(new BigDecimal("10"));
        invoice.setTaxAmount(new BigDecimal("1"));
        invoice.setTotalAmount(new BigDecimal("11"));

        VerificationResult result = service.verify(invoice);

        assertTrue(
                result.getMissingFields().contains("invoiceNumber")
        );

        assertEquals(
                "NEEDS_REVIEW",
                result.getRiskLevel()
        );

        verify(repository).save(any(VerificationResult.class));
    }
}
