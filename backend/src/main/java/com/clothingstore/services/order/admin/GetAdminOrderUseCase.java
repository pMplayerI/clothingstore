package com.clothingstore.services.order.admin;

import com.clothingstore.models.order.Order;
import com.clothingstore.repositories.persistence.order.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetAdminOrderUseCase {

    private final OrderRepository orderRepository;

    public GetAdminOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Optional<Order> execute(String orderCode) {
        return orderRepository.findByOrderCode(orderCode);
    }
}
