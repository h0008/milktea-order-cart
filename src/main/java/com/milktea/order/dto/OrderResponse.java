package com.milktea.order.dto;

import com.milktea.order.entity.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private Long id;
    private String userEmail;
    private LocalDateTime createdAt;
    private OrderStatus status;
    private BigDecimal totalMoney;
    private List<OrderDetailResponse> details;
}
