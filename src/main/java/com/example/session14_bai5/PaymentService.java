package com.example.session14_bai5;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.util.List;

public class PaymentService {

    private ProductRepository productRepo;
    private WalletRepository walletRepo;
    private VendorService vendorService;

    public PaymentService(ProductRepository productRepo,
                          WalletRepository walletRepo,
                          VendorService vendorService) {
        this.productRepo = productRepo;
        this.walletRepo = walletRepo;
        this.vendorService = vendorService;
    }
    @Transactional
    public void checkout(Long walletId, List<OrderItem> items) {

        Wallet wallet = walletRepo.find(walletId);

        int total = items.stream()
                .mapToInt(i -> i.getProduct().getPrice() * i.getQuantity())
                .sum();

        if (wallet.getBalance() < total) {
            throw new RuntimeException("Không đủ tiền");
        }
        wallet.setBalance(wallet.getBalance() - total);
        walletRepo.save(wallet);
        for (OrderItem item : items) {
            vendorService.processVendor(item);
        }
    }
}
