package com.example.session14_bai5.service;

import com.example.session14_bai5.entity.Vendor;
import com.example.session14_bai5.exception.ResourceNotFoundException;
import com.example.session14_bai5.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VendorService {

    private final VendorRepository vendorRepository;


    @Transactional(readOnly = true)
    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }


    @Transactional(readOnly = true)
    public Vendor getVendor(Long vendorId) {
        return vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor không tồn tại"));
    }


    @Transactional(readOnly = true)
    public List<Vendor> getActiveVendors() {
        return vendorRepository.findByStatus("ACTIVE");
    }
}

