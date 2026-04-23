package org.example.javaweb_ss14_bai5.model;

import jakarta.persistence.*;

@Entity
@Table(name = "vendors")
public class Vendor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String vendorName;

    private double revenue;

    public Vendor() {
    }

    public Vendor(String vendorName, double revenue) {
        this.vendorName = vendorName;
        this.revenue = revenue;
    }

    public Long getId() {
        return id;
    }

    public String getVendorName() {
        return vendorName;
    }

    public double getRevenue() {
        return revenue;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }
}