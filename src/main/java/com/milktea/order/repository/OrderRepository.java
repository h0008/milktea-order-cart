package com.milktea.order.repository;

import com.milktea.order.entity.Order;
import com.milktea.order.entity.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = {"orderDetails", "orderDetails.product"})
    List<Order> findByUserEmailOrderByCreatedAtDesc(String userEmail);

    @EntityGraph(attributePaths = {"orderDetails", "orderDetails.product"})
    List<Order> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"orderDetails", "orderDetails.product"})
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findOrderWithDetailsById(@Param("id") Long id);
}
