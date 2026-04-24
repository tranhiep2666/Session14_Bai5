package com.example.session14_bai5.service;

import com.example.session14_bai5.entity.Order;
import com.example.session14_bai5.entity.Wallet;
import com.example.session14_bai5.repository.OrderRepository;
import com.example.session14_bai5.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final OrderRepository orderRepository;
    private final WalletRepository walletRepository;


    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenue() {
        List<Order> successOrders = orderRepository.findByStatus("SUCCESS");
        return successOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    @Transactional(readOnly = true)
    public Long getSuccessfulTransactionCount() {
        return orderRepository.findByStatus("SUCCESS").stream().count();
    }
    @Transactional(readOnly = true)
    public Long getFailedTransactionCount() {
        return orderRepository.findByStatus("FAILED").stream().count();
    }


    @Transactional(readOnly = true)
    public Long getPendingTransactionCount() {
        return orderRepository.findByStatus("PROCESSING").stream().count();
    }

    @Transactional(readOnly = true)
    public Long getTotalWalletCount() {
        return walletRepository.count();
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalWalletBalance() {
        List<Wallet> wallets = walletRepository.findAll();
        return wallets.stream()
                .map(Wallet::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public BigDecimal getAverageOrderValue() {
        List<Order> successOrders = orderRepository.findByStatus("SUCCESS");
        if (successOrders.isEmpty()) return BigDecimal.ZERO;
        
        BigDecimal total = successOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return total.divide(new BigDecimal(successOrders.size()), 2, java.math.RoundingMode.HALF_UP);
    }
}

