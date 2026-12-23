package com.clothingstore.repositories.persistence.order;


import com.clothingstore.models.order.OrderItemJpaEntity;
import com.clothingstore.models.order.OrderJpaEntity;
import com.clothingstore.models.order.Order;
import com.clothingstore.models.order.OrderItem;
import com.clothingstore.models.order.OrderStatus;
import com.clothingstore.repositories.persistence.order.OrderRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;

    public OrderRepositoryImpl(OrderJpaRepository orderJpaRepository) {
        this.orderJpaRepository = orderJpaRepository;
    }

    @Override
    public Order save(Order order) {
        return toDomain(orderJpaRepository.save(toEntity(order)));
    }

    @Override
    public Optional<Order> findById(Long id) {
        return orderJpaRepository.findWithItemsById(id).map(this::toDomain);
    }

    @Override
    public Optional<Order> findByOrderCode(String orderCode) {
        return orderJpaRepository.findByOrderCode(orderCode).map(this::toDomain);
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        return orderJpaRepository.findByUserIdOrderByIdDesc(userId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Order> findAll() {
        return orderJpaRepository.findAllByOrderByIdDesc().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Order> findPendingCreatedBetween(LocalDateTime from, LocalDateTime to) {
        return orderJpaRepository.findTop100ByStatusAndCreatedAtBetweenOrderByIdAsc(OrderStatus.PENDING_PAYMENT, from, to).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void updateStatus(Long id, OrderStatus status) {
        OrderJpaEntity entity = orderJpaRepository.findById(id).orElseThrow();
        entity.setStatus(status);
        entity.setUpdatedAt(java.time.LocalDateTime.now());
        orderJpaRepository.save(entity);
    }

    private Order toDomain(OrderJpaEntity entity) {
        return new Order(
                entity.getId(),
                entity.getOrderCode(),
                entity.getUserId(),
                entity.getStatus(),
                entity.getSubtotal(),
                entity.getTotal(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getItems().stream()
                        .map(item -> new OrderItem(
                                item.getId(),
                                item.getVariantId(),
                                item.getProductSlug(),
                                item.getProductName(),
                                item.getSize(),
                                item.getColor(),
                                item.getUnitPrice(),
                                item.getQuantity(),
                                item.getLineTotal()))
                        .toList()
        );
    }

    private OrderJpaEntity toEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setId(order.id());
        entity.setOrderCode(order.orderCode());
        entity.setUserId(order.userId());
        entity.setStatus(order.status());
        entity.setSubtotal(order.subtotal());
        entity.setTotal(order.total());
        entity.setCreatedAt(order.createdAt());
        entity.setUpdatedAt(order.updatedAt());
        order.items().forEach(item -> {
            OrderItemJpaEntity itemEntity = new OrderItemJpaEntity();
            itemEntity.setId(item.id());
            itemEntity.setVariantId(item.variantId());
            itemEntity.setProductSlug(item.productSlug());
            itemEntity.setProductName(item.productName());
            itemEntity.setSize(item.size());
            itemEntity.setColor(item.color());
            itemEntity.setUnitPrice(item.unitPrice());
            itemEntity.setQuantity(item.quantity());
            itemEntity.setLineTotal(item.lineTotal());
            entity.addItem(itemEntity);
        });
        return entity;
    }
}
