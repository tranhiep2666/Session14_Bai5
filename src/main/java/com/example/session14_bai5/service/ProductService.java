package com.example.session14_bai5.service;

import com.example.session14_bai5.entity.Product;
import com.example.session14_bai5.exception.OutOfStockException;
import com.example.session14_bai5.exception.ResourceNotFoundException;
import com.example.session14_bai5.repository.ProductRepository;
import com.example.session14_bai5.dto.ProductDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Product getProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại"));
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByVendor(Long vendorId) {
        return productRepository.findByVendorVendorId(vendorId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void decreaseStock(Long productId, Integer quantity) {
        Product product = productRepository.findByIdWithLock(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại"));

        if (product.getStock() < quantity) {
            throw new OutOfStockException(
                    "Sản phẩm " + product.getProductName() + " không đủ hàng. " +
                    "Có: " + product.getStock() + ", yêu cầu: " + quantity
            );
        }

        product.setStock(product.getStock() - quantity);
        productRepository.save(product);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void increaseStock(Long productId, Integer quantity) {
        Product product = productRepository.findByIdWithLock(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại"));

        product.setStock(product.getStock() + quantity);
        productRepository.save(product);
    }

    private ProductDTO convertToDTO(Product product) {
        return new ProductDTO(
                product.getProductId(),
                product.getProductName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getVendor().getVendorId(),
                product.getVendor().getVendorName()
        );
    }
}

