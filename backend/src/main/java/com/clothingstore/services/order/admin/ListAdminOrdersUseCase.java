package com.clothingstore.services.order.admin;

import com.clothingstore.models.order.Order;
import com.clothingstore.repositories.persistence.order.OrderRepository;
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
