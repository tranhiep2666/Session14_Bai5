package com.example.session14_bai5.service;

import com.example.session14_bai5.entity.User;
import com.example.session14_bai5.entity.Wallet;
import com.example.session14_bai5.exception.ResourceNotFoundException;
import com.example.session14_bai5.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final WalletService walletService;


    @Transactional(readOnly = true)
    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng không tồn tại"));
    }


    @Transactional(readOnly = true)
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng không tồn tại"));
    }


    @Transactional
    public User createUser(String username, String fullName, String email, String password) {
        User user = new User();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);
        User savedUser = userRepository.save(user);
        
        // Tạo ví mặc định cho user
        walletService.createWallet(savedUser);
        
        return savedUser;
    }
}

