package com.clothingstore.application.checkout;

import com.clothingstore.domain.order.Order;
import com.clothingstore.ports.persistence.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetOrderUseCase {

    private final OrderRepository orderRepository;

    public GetOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Optional<Order> execute(Long userId, String orderCode) {
        return orderRepository.findByOrderCode(orderCode).filter(order -> order.userId().equals(userId));
    }
}
