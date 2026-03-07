package org.example.securitypractica.controller.swagerInterface;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.securitypractica.dto.RegistrationDto;
import org.example.securitypractica.dto.RegistrationResponse;

@Tag(name = "Сервис аутентификации пользователей", description = "Регистрация и вход в систему")
public interface AuthApi {

    @Operation(summary = "Регистрация нового пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Пользователь успешно создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации или пользователь уже существует")
    })
    RegistrationResponse registration(RegistrationDto registrationDto, HttpServletRequest request, HttpServletResponse response);

    @Operation(summary = "Вход в систему (получение сессии)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешный вход"),
            @ApiResponse(responseCode = "401", description = "Неверные учетные данные")
    })
    RegistrationResponse signIn(RegistrationDto registrationDto, HttpServletRequest request, HttpServletResponse response);
}
