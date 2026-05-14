package com.medikart.controller;

import com.medikart.dto.AddToCartRequest;
import com.medikart.dto.CartResponse;
import com.medikart.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.medikart.dto.UpdateCartQuantityRequest;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public CartResponse addToCart(
            @Valid @RequestBody AddToCartRequest request
    ) {

        return cartService.addToCart(request);
    }

    @GetMapping
    public CartResponse getCart() {

        return cartService.getCart();
    }

    @PutMapping("/update")
    public CartResponse updateCartQuantity(
            @Valid @RequestBody UpdateCartQuantityRequest request
    ) {

        return cartService.updateCartQuantity(request);
    }

    @DeleteMapping("/remove/{cartItemId}")
    public String removeCartItem(
            @PathVariable Long cartItemId
    ) {

        return cartService.removeCartItem(cartItemId);
    }

    @DeleteMapping("/clear")
    public String clearCart() {

        return cartService.clearCart();
    }
}