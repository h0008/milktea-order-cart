package com.milktea.order.controller;

import com.milktea.order.common.ResponseWrapper;
import com.milktea.order.dto.CreateOrderRequest;
import com.milktea.order.dto.OrderResponse;
import com.milktea.order.dto.UpdateOrderStatusRequest;
import com.milktea.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'USER')")
    public ResponseEntity<ResponseWrapper<OrderResponse>> create(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseWrapper.ok(orderService.create(request)));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'USER')")
    public ResponseEntity<ResponseWrapper<List<OrderResponse>>> myOrders() {
        return ResponseEntity.ok(ResponseWrapper.ok(orderService.myOrders()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<ResponseWrapper<List<OrderResponse>>> allOrders() {
        return ResponseEntity.ok(ResponseWrapper.ok(orderService.allOrders()));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<ResponseWrapper<OrderResponse>> updateStatus(@PathVariable Long id,
                                                                       @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(ResponseWrapper.ok(orderService.updateStatus(id, request)));
    }
}
