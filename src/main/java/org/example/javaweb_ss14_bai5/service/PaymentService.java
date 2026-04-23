package org.example.javaweb_ss14_bai5.service;

import org.example.javaweb_ss14_bai5.model.*;
import org.example.javaweb_ss14_bai5.repository.OrderRepository;
import org.example.javaweb_ss14_bai5.repository.ProductRepository;
import org.example.javaweb_ss14_bai5.repository.VendorRepository;
import org.example.javaweb_ss14_bai5.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentService {

    private final WalletRepository walletRepository;
    private final ProductRepository productRepository;
    private final VendorRepository vendorRepository;
    private final OrderRepository orderRepository;
    private final AuditService auditService;

    public PaymentService(WalletRepository walletRepository,
                          ProductRepository productRepository,
                          VendorRepository vendorRepository,
                          OrderRepository orderRepository,
                          AuditService auditService) {
        this.walletRepository = walletRepository;
        this.productRepository = productRepository;
        this.vendorRepository = vendorRepository;
        this.orderRepository = orderRepository;
        this.auditService = auditService;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void processMultiVendorPayment(Long walletId, List<ItemRequest> items) {
        try {
            Wallet wallet = walletRepository.findById(walletId)
                    .orElseThrow(() -> new RuntimeException("Khong tim thay vi"));

            if (items == null || items.isEmpty()) {
                throw new RuntimeException("Gio hang trong");
            }

            double totalAmount = 0;
            List<Product> products = new ArrayList<>();

            for (ItemRequest item : items) {
                Product product = productRepository.findById(item.productId())
                        .orElseThrow(() -> new RuntimeException("Khong tim thay san pham ID = " + item.productId()));

                if (!"ACTIVE".equalsIgnoreCase(product.getStatus())) {
                    throw new RuntimeException("San pham khong con ban: " + product.getProductName());
                }

                if (item.quantity() <= 0) {
                    throw new RuntimeException("So luong phai > 0");
                }

                if (product.getStock() < item.quantity()) {
                    throw new RuntimeException("Khong du hang cho san pham: " + product.getProductName());
                }

                products.add(product);
                totalAmount += product.getPrice() * item.quantity();
            }

            if (wallet.getBalance() < totalAmount) {
                throw new RuntimeException("Vi khong du tien");
            }

            wallet.setBalance(wallet.getBalance() - totalAmount);

            Order order = new Order();
            order.setWallet(wallet);
            order.setStatus("PAID");
            order.setCreatedAt(LocalDateTime.now());
            order.setTotalAmount(totalAmount);

            List<OrderDetail> details = new ArrayList<>();

            for (int i = 0; i < items.size(); i++) {
                Product product = products.get(i);
                int quantity = items.get(i).quantity();

                product.setStock(product.getStock() - quantity);

                Vendor vendor = product.getVendor();
                double amount = quantity * product.getPrice();
                vendor.setRevenue(vendor.getRevenue() + amount);

                OrderDetail detail = new OrderDetail();
                detail.setOrder(order);
                detail.setProduct(product);
                detail.setVendor(vendor);
                detail.setQuantity(quantity);
                detail.setUnitPrice(product.getPrice());
                detail.setAmount(amount);

                details.add(detail);

                productRepository.save(product);
                vendorRepository.save(vendor);
            }

            order.setDetails(details);
            orderRepository.save(order);
            walletRepository.save(wallet);

            auditService.log("PAYMENT_SUCCESS", "Thanh toan thanh cong cho walletId = " + walletId + ", total = " + totalAmount);

            System.out.println("Thanh toan thanh cong.");
            System.out.println("Order ID: " + order.getId() + " | Tong tien: " + totalAmount);

        } catch (Exception e) {
            auditService.log("PAYMENT_FAILED", "Thanh toan that bai cho walletId = " + walletId + " | Ly do: " + e.getMessage());
            throw e;
        }
    }

    public record ItemRequest(Long productId, int quantity) {
    }
}