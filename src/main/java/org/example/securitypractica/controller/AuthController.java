package org.example.securitypractica.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.securitypractica.controller.swagerInterface.AuthApi;
import org.example.securitypractica.dto.RegistrationDto;
import org.example.securitypractica.dto.RegistrationResponse;
import org.example.securitypractica.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController implements AuthApi {

    private final AuthService authService;

    @Override
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/sign-up")
    public RegistrationResponse registration(@RequestBody @Valid RegistrationDto registrationDto, HttpServletRequest request, HttpServletResponse response) {
        return authService.authenticateAndRegister(registrationDto, request, response);
    }

    @Override
    @PostMapping("/sign-in")
    public RegistrationResponse signIn(@RequestBody @Valid RegistrationDto registrationDto, HttpServletRequest request, HttpServletResponse response) {
        return authService.authenticateAndSignIn(registrationDto, request, response);
    }
}

