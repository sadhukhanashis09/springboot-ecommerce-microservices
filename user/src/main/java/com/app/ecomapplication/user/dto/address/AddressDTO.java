package com.app.ecomapplication.user.dto.address;

import lombok.Data;

@Data
public class AddressDTO {
    private String street;
    private String city;
    private String state;
    private String pincode;
    private String country;

    // Getters and Setters
}
