package org.example.securitypractica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationDto {
    @NotBlank(message = "Имя пользователя обязательно для заполнения")
    @Size(min = 3, max = 20, message = "Имя пользователя должно содержать от 6 до 20 символов")
    private String username;

    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 6, max = 60, message = "Пароль должен быть длиной от 6 до 60 символов")
    private String password;
}