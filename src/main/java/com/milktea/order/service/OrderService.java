package com.milktea.order.service;

import com.milktea.order.dto.CreateOrderItemRequest;
import com.milktea.order.dto.CreateOrderRequest;
import com.milktea.order.dto.OrderDetailResponse;
import com.milktea.order.dto.OrderResponse;
import com.milktea.order.dto.UpdateOrderStatusRequest;
import com.milktea.order.entity.Order;
import com.milktea.order.entity.OrderDetail;
import com.milktea.order.entity.OrderStatus;
import com.milktea.order.entity.Product;
import com.milktea.order.exception.ApiException;
import com.milktea.order.repository.OrderRepository;
import com.milktea.order.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        String email = currentUserEmail();
        Order order = Order.builder()
                .userEmail(email)
                .createdAt(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .totalMoney(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (CreateOrderItemRequest item : request.getItems()) {
            Product product = productRepository.findLockedById(item.getProductId())
                    .orElseThrow(() -> new ApiException("Product not found: " + item.getProductId()));
            if (product.getStock() < item.getQuantity()) {
                throw new ApiException("Insufficient stock for product: " + product.getName());
            }
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);

            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(lineTotal);

            OrderDetail detail = OrderDetail.builder()
                    .order(order)
                    .product(product)
                    .quantity(item.getQuantity())
                    .priceBuy(product.getPrice())
                    .build();
            order.getOrderDetails().add(detail);
        }

        order.setTotalMoney(total);
        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> myOrders() {
        return orderRepository.findByUserEmailOrderByCreatedAtDesc(currentUserEmail())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> allOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findOrderWithDetailsById(id)
                .orElseThrow(() -> new ApiException("Order not found"));
        try {
            order.setStatus(OrderStatus.valueOf(request.getStatus().toUpperCase()));
        } catch (IllegalArgumentException ex) {
            throw new ApiException("Invalid order status");
        }
        return toResponse(orderRepository.save(order));
    }

    private String currentUserEmail() {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            throw new ApiException("Unauthorized");
        }
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private OrderResponse toResponse(Order order) {
        List<OrderDetailResponse> details = order.getOrderDetails().stream()
                .map(detail -> OrderDetailResponse.builder()
                        .productId(detail.getProduct().getId())
                        .productName(detail.getProduct().getName())
                        .quantity(detail.getQuantity())
                        .priceBuy(detail.getPriceBuy())
                        .subtotal(detail.getPriceBuy().multiply(BigDecimal.valueOf(detail.getQuantity())))
                        .build())
                .toList();
        return OrderResponse.builder()
                .id(order.getId())
                .userEmail(order.getUserEmail())
                .createdAt(order.getCreatedAt())
                .status(order.getStatus())
                .totalMoney(order.getTotalMoney())
                .details(details)
                .build();
    }
}
