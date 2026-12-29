
package com.invoice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;

import com.invoice.repository.InvoiceRepository;

class DuplicateDetectionServiceTest {

    @Test
    void normalizesVendorNames() {

        InvoiceRepository repository = mock(InvoiceRepository.class);

        DuplicateDetectionService service =
                new DuplicateDetectionService(repository);

        assertEquals(
                service.normalize("A&B Supplies Ltd."),
                service.normalize("A and B Supplies Ltd")
        );
    }
}
