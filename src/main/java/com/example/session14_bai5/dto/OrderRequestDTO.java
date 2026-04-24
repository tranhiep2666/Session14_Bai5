package com.example.session14_bai5.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequestDTO {
    private Long userId;
    private List<OrderItemDTO> items;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class OrderItemDTO {
    private Long productId;
    private Integer quantity;
}

