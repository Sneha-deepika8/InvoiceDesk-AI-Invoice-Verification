package com.invoice.entity;
import jakarta.persistence.*; import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
@Entity @Table(name="invoices",indexes={@Index(name="idx_invoice_number",columnList="invoice_number"),@Index(name="idx_invoice_vendor",columnList="vendor_id"),@Index(name="idx_invoice_status",columnList="status"),@Index(name="idx_invoice_created",columnList="created_at")})
public class Invoice {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="vendor_id") private Vendor vendor;
 @Column(name="invoice_number",length=100) private String invoiceNumber;
 @Column(name="invoice_date") private LocalDate invoiceDate;
 @Column(name="due_date") private LocalDate dueDate;
 @Column(length=10) private String currency;
 @Column(precision=12,scale=2) private BigDecimal subtotal,taxAmount,totalAmount;
 @Column(name="file_name") private String fileName;
 @Column(name="file_path",length=500) private String filePath;
 @Column(length=30) private String status="UPLOADED";
 @Column(name="risk_level",length=30) private String riskLevel="NEEDS_REVIEW";
 @Column(name="is_duplicate") private boolean duplicate;
 @Column(name="extraction_status",length=30) private String extractionStatus="PENDING";
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="uploaded_by") private User uploadedBy;
 @Column(name="created_at") private LocalDateTime createdAt=LocalDateTime.now();
 @Column(name="updated_at") private LocalDateTime updatedAt=LocalDateTime.now();
 @OneToMany(mappedBy="invoice",cascade=CascadeType.ALL,orphanRemoval=true) private List<InvoiceItem> items=new ArrayList<>();
 public void addItem(InvoiceItem item){items.add(item);item.setInvoice(this);}
 public void clearItems(){items.clear();}
 public Long getId(){return id;} public Vendor getVendor(){return vendor;} public void setVendor(Vendor v){vendor=v;}
 public String getInvoiceNumber(){return invoiceNumber;} public void setInvoiceNumber(String v){invoiceNumber=v;}
 public LocalDate getInvoiceDate(){return invoiceDate;} public void setInvoiceDate(LocalDate v){invoiceDate=v;}
 public LocalDate getDueDate(){return dueDate;} public void setDueDate(LocalDate v){dueDate=v;}
 public String getCurrency(){return currency;} public void setCurrency(String v){currency=v;}
 public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal v){subtotal=v;}
 public BigDecimal getTaxAmount(){return taxAmount;} public void setTaxAmount(BigDecimal v){taxAmount=v;}
 public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal v){totalAmount=v;}
 public String getFileName(){return fileName;} public void setFileName(String v){fileName=v;}
 public String getFilePath(){return filePath;} public void setFilePath(String v){filePath=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getRiskLevel(){return riskLevel;} public void setRiskLevel(String v){riskLevel=v;}
 public boolean isDuplicate(){return duplicate;} public void setDuplicate(boolean v){duplicate=v;}
 public String getExtractionStatus(){return extractionStatus;} public void setExtractionStatus(String v){extractionStatus=v;}
 @JsonIgnore public User getUploadedBy(){return uploadedBy;} public void setUploadedBy(User v){uploadedBy=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;} public void touch(){updatedAt=LocalDateTime.now();}
 public List<InvoiceItem> getItems(){return items;}
}
