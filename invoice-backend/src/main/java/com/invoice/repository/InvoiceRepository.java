package com.invoice.repository;
import com.invoice.entity.Invoice; import java.math.BigDecimal; import java.time.LocalDate; import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface InvoiceRepository extends JpaRepository<Invoice,Long>{
 List<Invoice> findAllByOrderByCreatedAtDesc();
 List<Invoice> findByVendor_IdAndInvoiceNumberIgnoreCase(Long vendorId,String invoiceNumber);
 List<Invoice> findByInvoiceDateAndTotalAmount(LocalDate date, BigDecimal total);
 long countByStatus(String status); long countByExtractionStatus(String status); long countByDuplicateTrue();
}
