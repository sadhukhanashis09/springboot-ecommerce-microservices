package com.app.ecomapplication.user.mapper;


import com.app.ecomapplication.user.dto.user.request.UserRequestDTO;
import com.app.ecomapplication.user.dto.user.response.UserResponseDTO;
import com.app.ecomapplication.user.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    private final AddressMapper addressMapper;

    public UserMapper(AddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }

    // ✅ CREATE mapping from UserDTO to UserModel and Persist in DB
    public User toUserModel(UserRequestDTO dto) {
        User user = new User();

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        //user.setRole(dto.getRole());

        user.setAddress(addressMapper.toAddressModel(dto.getAddress()));

        return user;
    }

    //To Update user from UserDTO to UserModel and Persist in DB
    public void updateUserFromDTO(UserRequestDTO dto, User user) {

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setAddress(addressMapper.toAddressModel(dto.getAddress()));

    }

    // ✅ RESPONSE mapping UserModel to UserDTO
    public UserResponseDTO toUserResponseDTO(User user) {

        UserResponseDTO dto = new UserResponseDTO();

        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRole(user.getRole().name());

        dto.setAddress(addressMapper.toAddressDTO(user.getAddress()));

        return dto;
    }
}