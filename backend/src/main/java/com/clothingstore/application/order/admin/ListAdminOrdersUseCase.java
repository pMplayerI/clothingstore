package com.clothingstore.application.order.admin;

import com.clothingstore.domain.order.Order;
import com.clothingstore.ports.persistence.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListAdminOrdersUseCase {

    private final OrderRepository orderRepository;

    public ListAdminOrdersUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> execute() {
        return orderRepository.findAll();
    }
}
