package com.clothingstore.application.order.admin;

import com.clothingstore.domain.order.Order;
import com.clothingstore.ports.persistence.OrderRepository;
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
