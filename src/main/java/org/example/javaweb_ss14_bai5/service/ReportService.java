package org.example.javaweb_ss14_bai5.service;

import org.example.javaweb_ss14_bai5.model.Vendor;
import org.example.javaweb_ss14_bai5.repository.VendorRepository;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final VendorRepository vendorRepository;

    public ReportService(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    public void showRevenue() {
        System.out.println("===== THONG KE DOANH THU =====");
        for (Vendor v : vendorRepository.findAll()) {
            System.out.println("Vendor: " + v.getVendorName() + " | Revenue: " + v.getRevenue());
        }
    }
}