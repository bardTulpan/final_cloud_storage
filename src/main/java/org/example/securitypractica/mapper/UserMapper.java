package org.example.securitypractica.mapper;

import org.example.securitypractica.dto.RegistrationDto;
import org.example.securitypractica.dto.RegistrationResponse;
import org.example.securitypractica.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public RegistrationResponse toRegistrationResponseDto(User user) {
        return new RegistrationResponse(user.getUsername());
    }

    public RegistrationResponse toRegistrationResponseDto(RegistrationDto registrationDto) {
        return new RegistrationResponse(registrationDto.getUsername());
    }
}
