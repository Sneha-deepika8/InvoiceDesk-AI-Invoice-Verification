package com.invoice.repository;
import com.invoice.entity.Vendor; import java.util.Optional; import org.springframework.data.jpa.repository.JpaRepository;
public interface VendorRepository extends JpaRepository<Vendor,Long>{ Optional<Vendor> findFirstByNormalizedVendorName(String name); }
