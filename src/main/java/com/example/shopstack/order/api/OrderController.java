package com.example.shopstack.order.api;

import com.example.shopstack.order.application.OrderService;
import com.example.shopstack.order.domain.Order;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

record CreateOrderRequest(@NotEmpty List<OrderService.Item> items) {
}

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public Order create(@Valid @RequestBody CreateOrderRequest req, Authentication auth) {
        return service.createForEmail(auth.getName(), req.items());
    }
}
