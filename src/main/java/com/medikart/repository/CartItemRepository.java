package com.medikart.repository;

import com.medikart.entity.Cart;
import com.medikart.entity.CartItem;
import com.medikart.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByCart(Cart cart);

    Optional<CartItem> findByCartAndMedicine(
            Cart cart,
            Medicine medicine
    );
}