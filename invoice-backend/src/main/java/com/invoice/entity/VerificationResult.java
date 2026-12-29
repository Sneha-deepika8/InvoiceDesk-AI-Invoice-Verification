package com.invoice.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="verification_results")
public class VerificationResult {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="invoice_id",nullable=false) private Invoice invoice;
 @Column(name="missing_fields",columnDefinition="TEXT") private String missingFields;
 @Column(name="calculation_valid") private boolean calculationValid;
 @Column(name="duplicate_detected") private boolean duplicateDetected;
 @Column(name="verification_message",columnDefinition="TEXT") private String verificationMessage;
 @Column(name="risk_level",length=30) private String riskLevel;
 @Column(name="verified_at") private LocalDateTime verifiedAt=LocalDateTime.now();
 public Long getId(){return id;} public Invoice getInvoice(){return invoice;} public void setInvoice(Invoice v){invoice=v;}
 public String getMissingFields(){return missingFields;} public void setMissingFields(String v){missingFields=v;}
 public boolean isCalculationValid(){return calculationValid;} public void setCalculationValid(boolean v){calculationValid=v;}
 public boolean isDuplicateDetected(){return duplicateDetected;} public void setDuplicateDetected(boolean v){duplicateDetected=v;}
 public String getVerificationMessage(){return verificationMessage;} public void setVerificationMessage(String v){verificationMessage=v;}
 public String getRiskLevel(){return riskLevel;} public void setRiskLevel(String v){riskLevel=v;}
 public LocalDateTime getVerifiedAt(){return verifiedAt;}
}
