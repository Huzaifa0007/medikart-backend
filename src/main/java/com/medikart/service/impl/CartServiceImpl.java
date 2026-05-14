package com.medikart.service.impl;

import com.medikart.dto.AddToCartRequest;
import com.medikart.dto.CartItemResponse;
import com.medikart.dto.CartResponse;
import com.medikart.entity.Cart;
import com.medikart.entity.CartItem;
import com.medikart.entity.Medicine;
import com.medikart.entity.User;
import com.medikart.repository.CartItemRepository;
import com.medikart.repository.CartRepository;
import com.medikart.repository.MedicineRepository;
import com.medikart.repository.UserRepository;
import com.medikart.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.medikart.dto.UpdateCartQuantityRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;

    @Override
    public CartResponse addToCart(AddToCartRequest request) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .user(user)
                            .createdAt(LocalDateTime.now())
                            .build();

                    return cartRepository.save(newCart);
                });

        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        if (medicine.getStock() <= 0) {
            throw new RuntimeException("Medicine out of stock");
        }

        CartItem cartItem = cartItemRepository
                .findByCartAndMedicine(cart, medicine)
                .orElse(null);

        if (cartItem != null) {

            int updatedQuantity =
                    cartItem.getQuantity() + request.getQuantity();

            if (updatedQuantity > medicine.getStock()) {
                throw new RuntimeException("Quantity exceeds stock");
            }

            cartItem.setQuantity(updatedQuantity);

        } else {

            if (request.getQuantity() > medicine.getStock()) {
                throw new RuntimeException("Quantity exceeds stock");
            }

            cartItem = CartItem.builder()
                    .cart(cart)
                    .medicine(medicine)
                    .quantity(request.getQuantity())
                    .build();
        }

        cartItemRepository.save(cartItem);

        return buildCartResponse(cart);
    }

    @Override
    public CartResponse getCart() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        return buildCartResponse(cart);
    }

    @Override
    public CartResponse updateCartQuantity(
            UpdateCartQuantityRequest request
    ) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        CartItem cartItem = cartItemRepository.findById(
                request.getCartItemId()
        ).orElseThrow(() ->
                new RuntimeException("Cart item not found")
        );

        // Security check
        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Unauthorized cart access");
        }

        Medicine medicine = cartItem.getMedicine();

        if (request.getQuantity() > medicine.getStock()) {
            throw new RuntimeException("Quantity exceeds stock");
        }

        // Remove item if quantity <= 0
        if (request.getQuantity() <= 0) {

            cartItemRepository.delete(cartItem);

        } else {

            cartItem.setQuantity(request.getQuantity());

            cartItemRepository.save(cartItem);
        }

        return buildCartResponse(cart);
    }

    @Override
    public String removeCartItem(Long cartItemId) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() ->
                        new RuntimeException("Cart item not found")
                );

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Unauthorized cart access");
        }

        cartItemRepository.delete(cartItem);

        return "Item removed successfully";
    }

    @Override
    public String clearCart() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        List<CartItem> cartItems =
                cartItemRepository.findByCart(cart);

        cartItemRepository.deleteAll(cartItems);

        return "Cart cleared successfully";
    }

    private CartResponse buildCartResponse(Cart cart) {

        List<CartItem> cartItems =
                cartItemRepository.findByCart(cart);

        List<CartItemResponse> itemResponses =
                cartItems.stream()
                        .map(item -> {

                            BigDecimal subtotal =
                                    item.getMedicine()
                                            .getPrice()
                                            .multiply(
                                                    BigDecimal.valueOf(
                                                            item.getQuantity()
                                                    )
                                            );

                            return CartItemResponse.builder()
                                    .cartItemId(item.getId())
                                    .medicineId(item.getMedicine().getId())
                                    .medicineName(item.getMedicine().getName())
                                    .imageUrl(item.getMedicine().getImageUrl())
                                    .quantity(item.getQuantity())
                                    .price(item.getMedicine().getPrice())
                                    .subtotal(subtotal)
                                    .build();
                        })
                        .toList();

        BigDecimal totalAmount = itemResponses.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder()
                .items(itemResponses)
                .totalAmount(totalAmount)
                .build();
    }
}