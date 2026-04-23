package org.example.javaweb_ss14_bai5.repository;

import org.example.javaweb_ss14_bai5.model.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorRepository extends JpaRepository<Vendor, Long> {
}