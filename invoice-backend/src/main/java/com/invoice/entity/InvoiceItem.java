package com.invoice.entity;
import jakarta.persistence.*; import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="invoice_items")
public class InvoiceItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="invoice_id",nullable=false) private Invoice invoice;
 @Column(length=500) private String description;
 @Column(precision=12,scale=2) private BigDecimal quantity,unitPrice;
 @Column(name="tax_percentage",precision=5,scale=2) private BigDecimal taxPercentage;
 @Column(name="line_total",precision=12,scale=2) private BigDecimal lineTotal;
 @Column(name="created_at") private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} @JsonIgnore public Invoice getInvoice(){return invoice;} public void setInvoice(Invoice v){invoice=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public BigDecimal getQuantity(){return quantity;} public void setQuantity(BigDecimal v){quantity=v;}
 public BigDecimal getUnitPrice(){return unitPrice;} public void setUnitPrice(BigDecimal v){unitPrice=v;}
 public BigDecimal getTaxPercentage(){return taxPercentage;} public void setTaxPercentage(BigDecimal v){taxPercentage=v;}
 public BigDecimal getLineTotal(){return lineTotal;} public void setLineTotal(BigDecimal v){lineTotal=v;}
}
