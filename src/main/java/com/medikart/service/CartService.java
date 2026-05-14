package com.medikart.service;

import com.medikart.dto.AddToCartRequest;
import com.medikart.dto.CartResponse;
import com.medikart.dto.UpdateCartQuantityRequest;

public interface CartService {

    CartResponse addToCart(AddToCartRequest request);

    CartResponse getCart();

    CartResponse updateCartQuantity(
            UpdateCartQuantityRequest request
    );

    String removeCartItem(Long cartItemId);

    String clearCart();
}