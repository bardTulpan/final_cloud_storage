package org.example.securitypractica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationResponse {
    @NotBlank(message = "Имя пользователя в ответе не может быть пустым")
    @Size(min = 6, max = 20, message = "Имя пользователя в ответе должно быть от 6 до 20 символов")
    private String username;

}