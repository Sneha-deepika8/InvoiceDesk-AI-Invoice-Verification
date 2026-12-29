package com.invoice.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="audit_logs")
public class AuditLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="invoice_id",nullable=false) private Invoice invoice;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
 @Column(nullable=false,length=100) private String action;
 @Column(columnDefinition="TEXT") private String description;
 @Column(name="created_at") private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public Invoice getInvoice(){return invoice;} public void setInvoice(Invoice v){invoice=v;}
 public User getUser(){return user;} public void setUser(User v){user=v;} public String getAction(){return action;} public void setAction(String v){action=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
}
