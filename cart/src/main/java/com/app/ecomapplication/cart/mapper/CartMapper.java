package com.app.ecomapplication.cart.mapper;


import com.app.ecomapplication.cart.dto.CartDTO;
import com.app.ecomapplication.cart.dto.CartResponseDTO;
import com.app.ecomapplication.cart.model.Cart;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CartMapper {
    public CartResponseDTO mapToDTO(Cart cart) {
        List<CartDTO> itemDTOs = cart.getItems().stream()
                .map(item -> CartDTO.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .category(item.getCategory())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .toList();

        BigDecimal totalAmount = itemDTOs.stream()
                .map(CartDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponseDTO.builder()
                .id(cart.getId())
                .userId(cart.getUserId())
                .items(itemDTOs)
                .totalAmount(totalAmount)
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();
    }
}
