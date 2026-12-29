package com.invoice.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate; import java.util.*;
public class UpdateInvoiceRequest {
 public String vendorName,vendorAddress,invoiceNumber,currency;
 public LocalDate invoiceDate,dueDate;
 @DecimalMin("0.00") public BigDecimal subtotal,taxAmount,totalAmount;
 public List<InvoiceData.ItemData> items=new ArrayList<>();
}
