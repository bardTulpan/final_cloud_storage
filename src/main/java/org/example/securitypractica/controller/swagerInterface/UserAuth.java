package org.example.securitypractica.controller.swagerInterface;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.securitypractica.dto.RegistrationResponse;

import java.security.Principal;

@Tag(name = "Пользователь", description = "Операции с пользователем")
public interface UserAuth {

    @Operation(summary = "Получение информации о текущем пользователе")
    RegistrationResponse getCurrentUser(@Parameter(hidden = true) Principal principal);
}
