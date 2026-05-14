package com.medikart.service;

import com.medikart.dto.OrderResponse;
import com.medikart.dto.PlaceOrderResponse;
import com.medikart.dto.AdminDashboardResponse;

import java.util.List;

public interface OrderService {

    PlaceOrderResponse placeOrder();

    List<OrderResponse> getMyOrders();

    OrderResponse getOrderById(Long orderId);

    AdminDashboardResponse getDashboardStats();

    String cancelOrder(Long orderId);

    List<OrderResponse> getAllOrders();

    String updateOrderStatus(
            Long orderId,
            String status
    );
}