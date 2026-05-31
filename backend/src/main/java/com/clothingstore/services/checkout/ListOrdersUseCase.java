package com.clothingstore.services.checkout;

import com.clothingstore.models.order.Order;
import com.clothingstore.repositories.persistence.order.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListOrdersUseCase {

    private final OrderRepository orderRepository;

    public ListOrdersUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> execute(Long userId) {
        return orderRepository.findByUserId(userId);
    }
}
