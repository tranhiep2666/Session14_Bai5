package com.example.session14_bai5.service;

import com.example.session14_bai5.entity.*;
import com.example.session14_bai5.exception.ResourceNotFoundException;
import com.example.session14_bai5.repository.*;
import com.example.session14_bai5.dto.OrderResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProductService productService;
    private final WalletService walletService;
    private final UserRepository userRepository;
    private final VendorRepository vendorRepository;

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public OrderResponseDTO createMultiVendorOrder(Long userId, Map<Long, Integer> productQuantities) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng không tồn tại"));

        Wallet wallet = walletService.getWallet(userId);
        BigDecimal totalAmount = BigDecimal.ZERO;
        Map<Product, Integer> products = new HashMap<>();

        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
            Product product = productService.getProduct(entry.getKey());
            Integer quantity = entry.getValue();

            if (product.getStock() < quantity) {
                throw new RuntimeException(
                        "Sản phẩm " + product.getProductName() + " không đủ hàng. " +
                        "Có: " + product.getStock() + ", yêu cầu: " + quantity
                );
            }

            products.put(product, quantity);
            totalAmount = totalAmount.add(product.getPrice().multiply(new BigDecimal(quantity)));
        }
        if (!walletService.hasEnoughBalance(userId, totalAmount)) {
            throw new RuntimeException("Số dư ví không đủ. Hiện có: " + wallet.getBalance() + ", cần: " + totalAmount);
        }
        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(totalAmount);
        order.setStatus("PROCESSING");
        Order savedOrder = orderRepository.save(order);
        for (Map.Entry<Product, Integer> entry : products.entrySet()) {
            Product product = entry.getKey();
            Integer quantity = entry.getValue();

            OrderDetail detail = new OrderDetail();
            detail.setOrder(savedOrder);
            detail.setProduct(product);
            detail.setQuantity(quantity);
            detail.setUnitPrice(product.getPrice());
            detail.setTotalPrice(product.getPrice().multiply(new BigDecimal(quantity)));
            orderDetailRepository.save(detail);
        }
        try {
            processPaymentByVendor(savedOrder, products, wallet);
            savedOrder.setStatus("SUCCESS");
            orderRepository.save(savedOrder);

            return convertToDTO(savedOrder);
        } catch (Exception e) {
            savedOrder.setStatus("FAILED");
            savedOrder.setFailureReason(e.getMessage());
            orderRepository.save(savedOrder);
            throw e;
        }
    }

    private void processPaymentByVendor(Order order, Map<Product, Integer> products, Wallet wallet) {
        Map<Vendor, List<Map.Entry<Product, Integer>>> vendorProducts = products.entrySet().stream()
                .collect(Collectors.groupingBy(
                        entry -> entry.getKey().getVendor(),
                        Collectors.toList()
                ));
        for (Map.Entry<Vendor, List<Map.Entry<Product, Integer>>> vendorEntry : vendorProducts.entrySet()) {
            processVendorPayment(wallet, vendorEntry.getValue());
        }
    }

    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    private void processVendorPayment(Wallet wallet, List<Map.Entry<Product, Integer>> products) {
        BigDecimal vendorTotal = BigDecimal.ZERO;
        List<Product> productList = new ArrayList<>();

        for (Map.Entry<Product, Integer> entry : products) {
            Product product = entry.getKey();
            Integer quantity = entry.getValue();
            vendorTotal = vendorTotal.add(product.getPrice().multiply(new BigDecimal(quantity)));
            productList.add(product);
        }

        for (Map.Entry<Product, Integer> entry : products) {
            productService.decreaseStock(entry.getKey().getProductId(), entry.getValue());
        }

        walletService.deductBalance(wallet.getWalletId(), vendorTotal);
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getUserOrders(Long userId) {
        return orderRepository.findByUserUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Order getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng không tồn tại"));
    }
    private OrderResponseDTO convertToDTO(Order order) {
        return OrderResponseDTO.builder()
                .orderId(order.getOrderId())
                .userId(order.getUser().getUserId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .failureReason(order.getFailureReason())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}

