package org.example.securitypractica.controller;

import org.example.securitypractica.controller.swagerInterface.UserAuth;
import org.example.securitypractica.dto.RegistrationResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/user")
public class UserController implements UserAuth {

    @Override
    @GetMapping("/me")
    public RegistrationResponse getCurrentUser(Principal principal) {
        return new RegistrationResponse(principal.getName());
    }

}
