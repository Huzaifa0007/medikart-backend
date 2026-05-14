package com.medikart.service.impl;

import com.medikart.dto.OrderItemResponse;
import com.medikart.dto.OrderResponse;
import com.medikart.dto.PlaceOrderResponse;
import com.medikart.entity.*;
import com.medikart.enums.OrderStatus;
import com.medikart.repository.*;
import com.medikart.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.medikart.dto.AdminDashboardResponse;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final MedicineRepository medicineRepository;

    @Override
    public PlaceOrderResponse placeOrder() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        List<CartItem> cartItems =
                cartItemRepository.findByCart(cart);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            Medicine medicine = cartItem.getMedicine();

            if (cartItem.getQuantity() > medicine.getStock()) {
                throw new RuntimeException(
                        medicine.getName() + " is out of stock"
                );
            }

            BigDecimal subtotal =
                    medicine.getPrice().multiply(
                            BigDecimal.valueOf(cartItem.getQuantity())
                    );

            totalAmount = totalAmount.add(subtotal);
        }

        Order order = Order.builder()
                .user(user)
                .totalAmount(totalAmount)
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);

        List<OrderItemResponse> itemResponses =
                cartItems.stream()
                        .map(cartItem -> {

                            Medicine medicine =
                                    cartItem.getMedicine();

                            BigDecimal subtotal =
                                    medicine.getPrice().multiply(
                                            BigDecimal.valueOf(
                                                    cartItem.getQuantity()
                                            )
                                    );

                            OrderItem orderItem =
                                    OrderItem.builder()
                                            .order(savedOrder)
                                            .medicine(medicine)
                                            .quantity(
                                                    cartItem.getQuantity()
                                            )
                                            .price(medicine.getPrice())
                                            .subtotal(subtotal)
                                            .build();

                            orderItemRepository.save(orderItem);

                            medicine.setStock(
                                    medicine.getStock()
                                            - cartItem.getQuantity()
                            );

                            medicineRepository.save(medicine);

                            return OrderItemResponse.builder()
                                    .medicineId(medicine.getId())
                                    .medicineName(medicine.getName())
                                    .imageUrl(medicine.getImageUrl())
                                    .quantity(cartItem.getQuantity())
                                    .price(medicine.getPrice())
                                    .subtotal(subtotal)
                                    .build();
                        })
                        .toList();

        cartItemRepository.deleteAll(cartItems);

        return PlaceOrderResponse.builder()
                .orderId(savedOrder.getId())
                .items(itemResponses)
                .totalAmount(totalAmount)
                .status(savedOrder.getStatus())
                .createdAt(savedOrder.getCreatedAt())
                .build();
    }

    @Override
    public List<OrderResponse> getMyOrders() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders = orderRepository.findByUser(user);

        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return mapToOrderResponse(order);
    }

    @Override
    public String cancelOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new RuntimeException(
                    "Delivered order cannot be cancelled"
            );
        }

        List<OrderItem> orderItems =
                orderItemRepository.findByOrder(order);

        for (OrderItem orderItem : orderItems) {

            Medicine medicine = orderItem.getMedicine();

            medicine.setStock(
                    medicine.getStock() + orderItem.getQuantity()
            );

            medicineRepository.save(medicine);
        }

        order.setStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);

        return "Order cancelled successfully";
    }

    @Override
    public List<OrderResponse> getAllOrders() {

        List<Order> orders = orderRepository.findAll();

        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    @Override
    public String updateOrderStatus(
            Long orderId,
            String status
    ) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        OrderStatus newStatus;

        try {

            newStatus =
                    OrderStatus.valueOf(status.toUpperCase());

        } catch (Exception e) {

            throw new RuntimeException("Invalid order status");
        }

        order.setStatus(newStatus);

        orderRepository.save(order);

        return "Order status updated successfully";
    }

    private OrderResponse mapToOrderResponse(Order order) {

        List<OrderItem> orderItems =
                orderItemRepository.findByOrder(order);

        List<OrderItemResponse> itemResponses =
                orderItems.stream()
                        .map(orderItem -> OrderItemResponse.builder()
                                .medicineId(
                                        orderItem.getMedicine().getId()
                                )
                                .medicineName(
                                        orderItem.getMedicine().getName()
                                )
                                .imageUrl(
                                        orderItem.getMedicine().getImageUrl()
                                )
                                .quantity(orderItem.getQuantity())
                                .price(orderItem.getPrice())
                                .subtotal(orderItem.getSubtotal())
                                .build())
                        .toList();

        return OrderResponse.builder()
                .orderId(order.getId())
                .items(itemResponses)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }
    @Override
    public AdminDashboardResponse getDashboardStats() {

        long totalMedicines =
                medicineRepository.count();

        long totalOrders =
                orderRepository.count();

        BigDecimal totalRevenue =
                orderRepository.findAll()
                        .stream()
                        .map(Order::getTotalAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        return AdminDashboardResponse.builder()
                .totalMedicines(totalMedicines)
                .totalOrders(totalOrders)
                .totalRevenue(totalRevenue)
                .build();
    }
}