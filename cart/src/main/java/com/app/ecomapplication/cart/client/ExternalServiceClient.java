package com.app.ecomapplication.cart.client;

import com.app.ecomapplication.cart.dto.CartDTO;
import com.app.ecomapplication.cart.dto.ProductDTO;
import com.app.ecomapplication.cart.dto.UserDTO;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ExternalServiceClient {
    private static final Logger log =  LoggerFactory.getLogger(ExternalServiceClient.class);
    private final RestTemplate restTemplate;

    @Value("${services.user-service.url}")
    private String userServiceUrl;
    @Value("${services.product-service.url}")
    private String productServiceUrl;


    public ExternalServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public UserDTO getUserById(String userId){
        try{
            log.debug("Calling User Service: {}{}",userServiceUrl,userId);
            String url = userServiceUrl+"/{id}";
            UserDTO userDTO = restTemplate.getForObject(url,UserDTO.class,userId,userId);
            if (userDTO != null){
                log.info("User retrieved successfully: {} ({})", userDTO.getEmail(), userDTO.getId());
            }else {
                log.warn("User not found: {}", userId);
            }
            return userDTO;
        }catch (Exception e){
            log.error("Error calling User Service for userId: {}", userId, e);
            return null;
        }
    }

    public ProductDTO getProductById(Long productId){
        try{
            log.debug("Calling Product Service: {}{}",productServiceUrl,productId);
            String url = productServiceUrl+"/{id}";
            ProductDTO productDTO = restTemplate.getForObject(url,ProductDTO.class,productId);
            if (productDTO != null){
                log.info("Product retrieved successfully: {} (ID: {})", productDTO.getName(), productDTO.getId());
            }else {
                log.warn("Product not found: {}", productId);
            }
            return productDTO;
        }catch (Exception e){
            log.error("Error calling Product Service for userId: {}", productId, e);
            return null;
        }

    }


}
