package com.medikart.controller;

import com.medikart.dto.PlaceOrderResponse;
import com.medikart.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.medikart.dto.OrderResponse;
import com.medikart.dto.AdminDashboardResponse;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/place")
    public PlaceOrderResponse placeOrder() {

        return orderService.placeOrder();
    }

    @GetMapping("/my-orders")
    public List<OrderResponse> getMyOrders() {

        return orderService.getMyOrders();
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrderById(
            @PathVariable Long orderId
    ) {

        return orderService.getOrderById(orderId);
    }

    @PutMapping("/cancel/{orderId}")
    public String cancelOrder(
            @PathVariable Long orderId
    ) {

        return orderService.cancelOrder(orderId);
    }

    @GetMapping("/admin/all")
    public List<OrderResponse> getAllOrders() {

        return orderService.getAllOrders();
    }

    @GetMapping("/admin/dashboard")
    public AdminDashboardResponse getDashboardStats() {

        return orderService.getDashboardStats();
    }

    @PutMapping("/admin/status/{orderId}")
    public String updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody java.util.Map<String, String> body
    ) {

        return orderService.updateOrderStatus(
                orderId,
                body.get("status")
        );
    }
}