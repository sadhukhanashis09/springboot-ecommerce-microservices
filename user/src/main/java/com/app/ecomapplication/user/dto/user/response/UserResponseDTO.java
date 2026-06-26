package com.app.ecomapplication.user.dto.user.response;


import com.app.ecomapplication.user.dto.address.AddressDTO;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

@Data
@JsonPropertyOrder({
        "id",
        "firstName",
        "lastName",
        "email",
        "phoneNumber",
        "role",
        "address"
})
public class UserResponseDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String role;

    private AddressDTO address;

    // Getters and Setters
}
