package com.mlsshop.mls_shop_codefirst.api;

import com.mlsshop.mls_shop_codefirst.service.OrderService;
import com.mlsshop.mls_shop_codefirst.service.OrderSummary;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST API of the orders of a user. The business rules are in OrderService. */
@RestController
@RequestMapping("/api/users/{userId}/orders")
public class OrdersApiController {

    private final OrderService orderService;

    public OrdersApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** POST : turns the cart into an order. The body is optional: {"promoCode": "WELCOME10"}. */
    @PostMapping
    public ResponseEntity<OrderSummary> placeOrder(@PathVariable Integer userId,
                                                   @RequestBody(required = false) PlaceOrderRequest request) {
        String promoCode = request == null ? null : request.promoCode();
        OrderSummary order = orderService.placeOrder(userId, promoCode);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);   // 201 Created
    }

    /** GET : the orders of a user, newest first. */
    @GetMapping
    public List<OrderSummary> getOrders(@PathVariable Integer userId) {
        return orderService.getOrders(userId);
    }
}