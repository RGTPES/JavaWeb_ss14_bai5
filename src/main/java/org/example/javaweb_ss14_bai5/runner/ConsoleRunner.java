package org.example.javaweb_ss14_bai5.runner;

import org.example.javaweb_ss14_bai5.service.PaymentService;
import org.example.javaweb_ss14_bai5.service.ProductService;
import org.example.javaweb_ss14_bai5.service.ReportService;
import org.example.javaweb_ss14_bai5.service.WalletService;
import org.example.javaweb_ss14_bai5.util.InputHelper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ConsoleRunner implements CommandLineRunner {

    private final WalletService walletService;
    private final ProductService productService;
    private final PaymentService paymentService;
    private final ReportService reportService;

    public ConsoleRunner(WalletService walletService,
                         ProductService productService,
                         PaymentService paymentService,
                         ReportService reportService) {
        this.walletService = walletService;
        this.productService = productService;
        this.paymentService = paymentService;
        this.reportService = reportService;
    }

    @Override
    public void run(String... args) {
        while (true) {
            try {
                System.out.println("\n==============================");
                System.out.println("RIKKEI FLASH-PAYMENT");
                System.out.println("1. Nap tien vi");
                System.out.println("2. Xem danh sach san pham & kho");
                System.out.println("3. Thanh toan don hang da ben");
                System.out.println("4. Thong ke doanh thu");
                System.out.println("5. Xem vi");
                System.out.println("0. Thoat");
                System.out.println("==============================");

                int choice = InputHelper.inputInt("Chon chuc nang: ");

                switch (choice) {
                    case 1 -> {
                        long walletId = InputHelper.inputLong("Nhap walletId: ");
                        double amount = InputHelper.inputDouble("Nhap so tien can nap: ");
                        walletService.deposit(walletId, amount);
                        System.out.println("Nap tien thanh cong.");
                    }
                    case 2 -> productService.showAllProducts();
                    case 3 -> {
                        long walletId = InputHelper.inputLong("Nhap walletId: ");
                        int n = InputHelper.inputInt("Nhap so loai san pham muon mua: ");

                        List<PaymentService.ItemRequest> items = new ArrayList<>();
                        for (int i = 0; i < n; i++) {
                            long productId = InputHelper.inputLong("Nhap productId: ");
                            int quantity = InputHelper.inputInt("Nhap so luong: ");
                            items.add(new PaymentService.ItemRequest(productId, quantity));
                        }

                        paymentService.processMultiVendorPayment(walletId, items);
                    }
                    case 4 -> reportService.showRevenue();
                    case 5 -> {
                        long walletId = InputHelper.inputLong("Nhap walletId: ");
                        var wallet = walletService.getWallet(walletId);
                        System.out.println("Chu vi: " + wallet.getCustomerName());
                        System.out.println("So du: " + wallet.getBalance());
                    }
                    case 0 -> {
                        System.out.println("Thoat chuong trinh.");
                        return;
                    }
                    default -> System.out.println("Lua chon khong hop le.");
                }
            } catch (Exception e) {
                System.out.println("Giao dich that bai / Rollback: " + e.getMessage());
            }
        }
    }
}