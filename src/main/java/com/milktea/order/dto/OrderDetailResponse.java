package com.milktea.order.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class OrderDetailResponse {
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal priceBuy;
    private BigDecimal subtotal;
}
