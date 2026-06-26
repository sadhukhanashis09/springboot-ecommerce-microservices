package com.app.ecomapplication.cart.repository;


import com.app.ecomapplication.cart.model.Cart;
import com.app.ecomapplication.cart.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    CartItem findByCartAndProductId(Cart cart, Long productId);

    void deleteByCartAndProductId(Cart cart, Long productId);
}
