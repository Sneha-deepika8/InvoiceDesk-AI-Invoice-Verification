package com.invoice.dto;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.*;
public class InvoiceData {
 public String vendorName,vendorAddress,invoiceNumber,currency;
 public LocalDate invoiceDate,dueDate;
 public BigDecimal subtotal,taxAmount,totalAmount;
 public List<ItemData> items=new ArrayList<>();
 public static class ItemData { public String description; public BigDecimal quantity,unitPrice,taxPercentage,lineTotal; }
}
