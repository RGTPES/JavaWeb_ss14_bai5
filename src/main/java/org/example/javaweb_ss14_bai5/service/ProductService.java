package org.example.javaweb_ss14_bai5.service;

import org.example.javaweb_ss14_bai5.model.Product;
import org.example.javaweb_ss14_bai5.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public void showAllProducts() {
        System.out.println("===== DANH SACH SAN PHAM =====");
        for (Product p : productRepository.findAll()) {
            System.out.println(
                    "ID: " + p.getId()
                            + " | Ten: " + p.getProductName()
                            + " | Gia: " + p.getPrice()
                            + " | Kho: " + p.getStock()
                            + " | Vendor: " + p.getVendor().getVendorName()
                            + " | Trang thai: " + p.getStatus()
            );
        }
    }
}