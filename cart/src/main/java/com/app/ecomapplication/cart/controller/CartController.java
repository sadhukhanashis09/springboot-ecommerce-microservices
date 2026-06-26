package com.app.ecomapplication.cart.controller;


import com.app.ecomapplication.cart.dto.CartItemRequestDTO;
import com.app.ecomapplication.cart.dto.CartResponseDTO;
import com.app.ecomapplication.cart.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    public ResponseEntity<CartResponseDTO> addProductToCart(
            @RequestHeader ("X-User-Id") String userId,
            @RequestBody CartItemRequestDTO cartItemRequest
    ){
        CartResponseDTO response = cartService.addProductToCart(userId, cartItemRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<CartResponseDTO> getCartItems(@PathVariable String userId) {
        CartResponseDTO response = cartService.getCartItems(userId);
        return ResponseEntity.ok(response);
    }
    //Delete OR remove Cart Item
    @DeleteMapping("/item/{productId}")
    public ResponseEntity<Void> deleteCartItem(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable("productId") String productId
    ) {
        boolean isDeleted = cartService.deleteCartItem(userId, productId);

        return isDeleted
                ? ResponseEntity.noContent().build()   // 204 No Content
                : ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // 404 Not Found
    }
    //Clear Cart Post Checkout order
    @DeleteMapping("/clear-cart/{userId}")
    public ResponseEntity<Void> clearCart(@PathVariable String userId){
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }

}
