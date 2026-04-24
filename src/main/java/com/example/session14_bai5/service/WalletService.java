package com.example.session14_bai5.service;

import com.example.session14_bai5.entity.Wallet;
import com.example.session14_bai5.entity.User;
import com.example.session14_bai5.exception.InsufficientBalanceException;
import com.example.session14_bai5.exception.ResourceNotFoundException;
import com.example.session14_bai5.repository.WalletRepository;
import com.example.session14_bai5.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;


    @Transactional(propagation = Propagation.REQUIRED)
    public Wallet depositMoney(Long userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng không tồn tại"));

        Wallet wallet = walletRepository.findByUserUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Ví không tồn tại"));

        wallet.setBalance(wallet.getBalance().add(amount));
        return walletRepository.save(wallet);
    }


    @Transactional(readOnly = true)
    public Wallet getWallet(Long userId) {
        return walletRepository.findByUserUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Ví không tồn tại"));
    }


    public boolean hasEnoughBalance(Long userId, BigDecimal amount) {
        Wallet wallet = walletRepository.findByUserUserId(userId)
                .orElse(null);
        if (wallet == null) return false;
        return wallet.getBalance().compareTo(amount) >= 0;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void deductBalance(Long walletId, BigDecimal amount) {
        Wallet wallet = walletRepository.findByIdWithLock(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Ví không tồn tại"));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Số dư ví không đủ. Hiện có: " + wallet.getBalance());
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void refundBalance(Long walletId, BigDecimal amount) {
        Wallet wallet = walletRepository.findByIdWithLock(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Ví không tồn tại"));

        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);
    }


    @Transactional(propagation = Propagation.REQUIRED)
    public Wallet createWallet(User user) {
        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(BigDecimal.ZERO);
        return walletRepository.save(wallet);
    }
}

