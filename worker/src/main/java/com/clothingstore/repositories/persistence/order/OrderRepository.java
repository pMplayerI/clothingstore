package com.clothingstore.repositories.persistence.order;

import com.clothingstore.models.order.Order;
import com.clothingstore.models.order.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);

    Optional<Order> findById(Long id);

    Optional<Order> findByOrderCode(String orderCode);

    List<Order> findByUserId(Long userId);

    List<Order> findAll();

    void updateStatus(Long id, OrderStatus status);
}


