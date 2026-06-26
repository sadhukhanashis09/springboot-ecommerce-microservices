package com.app.ecomapplication.user.dto.user.request;

import com.app.ecomapplication.user.dto.address.AddressDTO;
import lombok.Data;

@Data

public class UserRequestDTO {
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private AddressDTO address;

    // Getters and Setters
}
