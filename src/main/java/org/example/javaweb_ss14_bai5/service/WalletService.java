package org.example.javaweb_ss14_bai5.service;

import org.example.javaweb_ss14_bai5.model.Wallet;
import org.example.javaweb_ss14_bai5.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Transactional
    public void deposit(Long walletId, double amount) {
        if (amount <= 0) {
            throw new RuntimeException("So tien nap phai > 0");
        }

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Khong tim thay vi"));

        wallet.setBalance(wallet.getBalance() + amount);
        walletRepository.save(wallet);
    }

    public Wallet getWallet(Long walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Khong tim thay vi"));
    }
}