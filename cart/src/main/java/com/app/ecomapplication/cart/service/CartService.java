package com.app.ecomapplication.cart.service;


import com.app.ecomapplication.cart.client.ExternalServiceClient;
import com.app.ecomapplication.cart.dto.CartItemRequestDTO;
import com.app.ecomapplication.cart.dto.CartResponseDTO;
import com.app.ecomapplication.cart.dto.ProductDTO;
import com.app.ecomapplication.cart.dto.UserDTO;
import com.app.ecomapplication.cart.mapper.CartMapper;
import com.app.ecomapplication.cart.model.Cart;
import com.app.ecomapplication.cart.model.CartItem;
import com.app.ecomapplication.cart.repository.CartItemRepository;
import com.app.ecomapplication.cart.repository.CartRepository;
import jakarta.transaction.Transactional;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Optional;
import org.slf4j.Logger;

@Service
public class CartService {

    private static  final Logger log = LoggerFactory.getLogger(CartService.class);
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CartMapper cartMapper;
    private final ExternalServiceClient externalServiceClient;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository, CartMapper cartMapper,  ExternalServiceClient externalServiceClient) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.cartMapper = cartMapper;
        this.externalServiceClient = externalServiceClient;

    }

    //  Add product to cart
    @Transactional
    public CartResponseDTO addProductToCart(String userId, CartItemRequestDTO cartItemRequest) {
    log.info("Adding product to cart - userId: {}, productId: {}, quantity: {}",
        userId, cartItemRequest.getProductId(), cartItemRequest.getQuantity());

        UserDTO user = externalServiceClient.getUserById(userId);
        if (user==null){
            log.error("User not found: {}", userId);
            throw new RuntimeException("User not found");
        }
        log.info("User validated: {} ({})", user.getFirstName(), user.getId());

        ProductDTO product = externalServiceClient.getProductById(cartItemRequest.getProductId());
        if (product==null){
            log.error("Product not found: {}", cartItemRequest.getProductId());
            throw new RuntimeException("Product not found");
        }
        log.info("Product details: {} (Price: {}, Stock: {})",
                product.getName(), product.getPrice(), product.getStockQuantity());
        if (!product.getIsActive()) {
            log.error("Product is not available: {}", product.getName());
            throw new RuntimeException("Product is not available");
        }

        if (cartItemRequest.getQuantity() <= 0) {
            log.error("Quantity must be greater than 0");
            throw new RuntimeException("Quantity must be greater than 0");
        }

        if (cartItemRequest.getQuantity() > product.getStockQuantity()) {
            log.error("Quantity requested ({}) exceeds available stock ({})",
                    cartItemRequest.getQuantity(), product.getStockQuantity());
            throw new RuntimeException("Quantity exceeds available stock");
        }

        Cart cart = cartRepository.findByUserId(Long.valueOf(userId))
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(Long.valueOf(userId));
                    log.info("Creating new cart for user: {}", userId);
                    return cartRepository.save(newCart);
                });

        Optional<CartItem> existingItemOpt = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(cartItemRequest.getProductId()))
                .findFirst();

        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            existingItem.setQuantity(existingItem.getQuantity() + cartItemRequest.getQuantity());
            existingItem.setSubtotal(existingItem.getUnitPrice()
                    .multiply(BigDecimal.valueOf(existingItem.getQuantity())));
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProductId(cartItemRequest.getProductId());
            newItem.setQuantity(cartItemRequest.getQuantity());
            newItem.setProductName(product.getName());
            newItem.setCategory(product.getCategory());
            newItem.setUnitPrice(product.getPrice());
            newItem.setSubtotal(product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItemRequest.getQuantity())));
            cart.getItems().add(newItem);
        }

        Cart savedCart = cartRepository.save(cart);
        //return mapToDTO(savedCart);
        return cartMapper.mapToDTO(savedCart);
    }

    //  Get cart items
    public CartResponseDTO getCartItems(String userId) {
        UserDTO user = externalServiceClient.getUserById(userId);
        if (user == null) {
            log.error("User not found: {}", userId);
            throw new RuntimeException("User not found");
        }

        Cart cart = cartRepository.findByUserId(Long.valueOf(userId))
                .orElseThrow(() -> {
                    log.error("Cart not found for user: {}", userId);
                    return new RuntimeException("Cart not found");
                });

        log.info("Retrieved cart with {} items", cart.getItems().size());
        return cartMapper.mapToDTO(cart);
    }

    //  Delete cart item
    @Transactional
    public boolean deleteCartItem(String userId, String productId) {
        log.info("Deleting cart item - userId: {}, productId: {}", userId, productId);

        UserDTO user = externalServiceClient.getUserById(userId);
        if (user == null) {
            log.warn("User not found: {}", userId);
            return false;
        }

        ProductDTO product = externalServiceClient.getProductById(Long.valueOf(productId));
        if (product == null) {
            log.warn("Product not found: {}", productId);
            return false;
        }

        Cart cart = cartRepository.findByUserId(Long.valueOf(userId))
                .orElse(null);
        if (cart == null) {
            log.warn("Cart not found for user: {}", userId);
            return false;
        }

        cartItemRepository.deleteByCartAndProductId(cart, Long.valueOf(productId));
        log.info("Cart item deleted successfully");
        return true;
    }

    public void clearCart(String userId) {
        Cart cart = cartRepository.findByUserId(Long.valueOf(userId)).orElseThrow(
                ()-> new RuntimeException("Cart Not found")
        );
        cart.getItems().clear();
        cartRepository.save(cart);
        log.info("Cart cleared successfully for userId: {}", userId);

    }
}


