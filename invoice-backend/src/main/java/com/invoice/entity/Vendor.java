package com.invoice.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="vendors",indexes=@Index(name="idx_vendor_normalized",columnList="normalized_vendor_name"))
public class Vendor {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="vendor_name",nullable=false,length=200) private String vendorName;
 @Column(name="normalized_vendor_name",nullable=false,length=200) private String normalizedVendorName;
 @Column(name="vendor_address",columnDefinition="TEXT") private String vendorAddress;
 @Column(name="created_at") private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public String getVendorName(){return vendorName;} public void setVendorName(String v){vendorName=v;}
 public String getNormalizedVendorName(){return normalizedVendorName;} public void setNormalizedVendorName(String v){normalizedVendorName=v;}
 public String getVendorAddress(){return vendorAddress;} public void setVendorAddress(String v){vendorAddress=v;}
}
