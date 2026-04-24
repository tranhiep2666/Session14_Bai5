package com.example.session14_bai5;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

public class VendorService {

    private ProductRepository productRepo;

    public VendorService(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processVendor(OrderItem item) {

        Product p = productRepo.find(item.getProduct().getId());

        if (p.getStock() < item.getQuantity()) {
            throw new RuntimeException("Vendor hết hàng");
        }

        p.setStock(p.getStock() - item.getQuantity());
        productRepo.save(p);
    }
}
