package com.clothingstore.adapters.web.checkout;

import com.clothingstore.adapters.web.CurrentUserResolver;
import com.clothingstore.application.checkout.CheckoutResult;
import com.clothingstore.application.checkout.CheckoutUseCase;
import com.clothingstore.application.checkout.GetOrderUseCase;
import com.clothingstore.application.checkout.ListOrdersUseCase;
import com.clothingstore.domain.order.Order;
import com.clothingstore.domain.payment.Payment;
import com.clothingstore.domain.user.User;
import com.clothingstore.ports.persistence.PaymentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CheckoutController {

    private final CurrentUserResolver currentUserResolver;
    private final CheckoutUseCase checkout;
    private final ListOrdersUseCase listOrders;
    private final GetOrderUseCase getOrder;
    private final PaymentRepository paymentRepository;

    public CheckoutController(
            CurrentUserResolver currentUserResolver,
            CheckoutUseCase checkout,
            ListOrdersUseCase listOrders,
            GetOrderUseCase getOrder,
            PaymentRepository paymentRepository
    ) {
        this.currentUserResolver = currentUserResolver;
        this.checkout = checkout;
        this.listOrders = listOrders;
        this.getOrder = getOrder;
        this.paymentRepository = paymentRepository;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(Authentication authentication) {
        try {
            User user = currentUserResolver.resolve(authentication);
            CheckoutResult result = checkout.execute(user.id());
            return ResponseEntity.ok(OrderResponse.from(result.order(), result.payment()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/orders")
    public List<OrderResponse> list(Authentication authentication) {
        User user = currentUserResolver.resolve(authentication);
        return listOrders.execute(user.id()).stream().map(this::toResponse).toList();
    }

    @GetMapping("/orders/{orderCode}")
    public ResponseEntity<OrderResponse> detail(@PathVariable String orderCode, Authentication authentication) {
        User user = currentUserResolver.resolve(authentication);
        return getOrder.execute(user.id(), orderCode)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private OrderResponse toResponse(Order order) {
        Payment payment = paymentRepository.findByOrderId(order.id()).orElseThrow();
        return OrderResponse.from(order, payment);
    }
}
