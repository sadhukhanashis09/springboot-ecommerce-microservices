package com.app.ecomapplication.order.client;

import com.app.ecomapplication.order.dto.CartDTO;
import com.app.ecomapplication.order.dto.ProductDTO;
import com.app.ecomapplication.order.dto.UserDTO;
import org.slf4j.LoggerFactory;

import  org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;;

@Component
public class ExternalServiceClient {
    private static final Logger log = LoggerFactory.getLogger(ExternalServiceClient.class);
    private final RestTemplate restTemplate;

    @Value("${services.user-service.url}")
    private String userServiceUrl;
    @Value("${services.product-service.url}")
    private String ProductServiceUrl;
    @Value("${services.cart-service.url}")
    private String cartServiceUrl;

    public ExternalServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public UserDTO getUserById(String userId) {
        try {
            log.debug("Calling User Service: {}{}", userServiceUrl, userId);
            String url = userServiceUrl + "/{id}";
            UserDTO userDTO = restTemplate.getForObject(url, UserDTO.class, userId, userId);
            if (userDTO != null) {
                log.info("User retrieved successfully: {} ({})", userDTO.getEmail(), userDTO.getId());
            } else {
                log.warn("User not found: {}", userId);
            }
            return userDTO;
        } catch (Exception e) {
            log.error("Error calling User Service for userId: {}", userId, e);
            return null;
        }
    }

    public ProductDTO getProductById(Long productId) {
        try {
            log.debug("Calling Product Service: {}{}", ProductServiceUrl, productId);
            String url = ProductServiceUrl + "/{id}";
            ProductDTO productDTO = restTemplate.getForObject(url, ProductDTO.class, productId);
            if (productDTO != null) {
                log.info("Product retrieved successfully: {} (ID: {})", productDTO.getName(), productDTO.getId());
            } else {
                log.warn("Product not found: {}", productId);
            }
            return productDTO;
        } catch (Exception e) {
            log.error("Error calling Product Service for userId: {}", productId, e);
            return null;
        }
    }
    public void updateStockQuantity(Long productId,Integer quantity){
        String url = ProductServiceUrl + "/{productId}/stock?quantity={quantity}";
        restTemplate.put(url,null,productId,quantity);
        log.info("Stock updated for product {}", productId);
    }

    public CartDTO getCartByUserId(String userId){
        try{
            log.debug("Calling Cart Service for userId: {}", userId);

            String url = cartServiceUrl+"/{id}";
            CartDTO cartDTO = restTemplate.getForObject(url,CartDTO.class,userId);
            if (cartDTO != null){
                log.info("cart retrieved successfully for user: {}", userId);
            }else {
                log.warn("cart not found for user: {}", userId);
            }
            return cartDTO;
        }catch (Exception e){
            log.error("Error calling User Service for userId: {}", userId, e);
            return null;
        }
    }

    public void clearCart (String userId){
        log.debug("Calling Cart Service for userId to clear cart: {}", userId);
        String url = cartServiceUrl+"/clear-cart/{userId}";
        restTemplate.delete(url,userId);
        log.info("Cart cleared successfully for userId: {}", userId);
    }

    public void restoreStockQuantity(String productId, Integer quantity) {
        String url = ProductServiceUrl + "/{productId}/restoreStock?quantity={quantity}";
        restTemplate.put(url,null,productId,quantity);
        log.info("Stock restored for product {}", productId);
    }
}
