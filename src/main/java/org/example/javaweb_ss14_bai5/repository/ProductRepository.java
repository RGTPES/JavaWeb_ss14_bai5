package org.example.javaweb_ss14_bai5.repository;

import org.example.javaweb_ss14_bai5.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}