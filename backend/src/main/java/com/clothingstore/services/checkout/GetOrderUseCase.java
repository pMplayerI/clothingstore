package com.clothingstore.services.checkout;

import com.clothingstore.models.order.Order;
import com.clothingstore.repositories.persistence.order.OrderRepository;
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
