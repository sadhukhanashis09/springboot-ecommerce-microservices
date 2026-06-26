package com.app.ecomapplication.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class CartItemRequestDTO {
    //private Long userId;
    private Long productId;
    private Integer quantity;
}
