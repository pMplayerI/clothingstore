package com.clothingstore.controllers.admin.order;

import com.clothingstore.dtos.checkout.OrderResponse;
import com.clothingstore.services.order.admin.GetAdminOrderUseCase;
import com.clothingstore.services.order.admin.ListAdminOrdersUseCase;
import com.clothingstore.models.order.Order;
import com.clothingstore.models.payment.Payment;
import com.clothingstore.repositories.persistence.payment.PaymentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final ListAdminOrdersUseCase listAdminOrders;
    private final GetAdminOrderUseCase getAdminOrder;
    private final PaymentRepository paymentRepository;

    public AdminOrderController(
            ListAdminOrdersUseCase listAdminOrders,
            GetAdminOrderUseCase getAdminOrder,
            PaymentRepository paymentRepository
    ) {
        this.listAdminOrders = listAdminOrders;
        this.getAdminOrder = getAdminOrder;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping
    public List<OrderResponse> list() {
        return listAdminOrders.execute().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{orderCode}")
    public ResponseEntity<OrderResponse> detail(@PathVariable String orderCode) {
        return getAdminOrder.execute(orderCode)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private OrderResponse toResponse(Order order) {
        Payment payment = paymentRepository.findByOrderId(order.id()).orElseThrow();
        return OrderResponse.from(order, payment);
    }
}
