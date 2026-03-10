package org.example.securitypractica.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.securitypractica.dto.RegistrationDto;
import org.example.securitypractica.dto.RegistrationResponse;
import org.example.securitypractica.entity.User;
import org.example.securitypractica.exception.UsernameExistsException;
import org.example.securitypractica.mapper.UserMapper;
import org.example.securitypractica.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    @Transactional
    public RegistrationResponse register(RegistrationDto registrationDto) {
        log.debug("Registering user: {}", registrationDto.getUsername());
        User user = new User(registrationDto.getUsername(), registrationDto.getPassword());

        if (userRepository.findByUsername(registrationDto.getUsername()).isPresent()) {
            log.warn("Username already exists: {}", registrationDto.getUsername());
            throw new UsernameExistsException("User with username: " + user.getUsername() + " already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_USER");
        userRepository.save(user);
        log.info("User registered successfully: {}", user.getUsername());

        return userMapper.toRegistrationResponseDto(user);
    }

    public RegistrationResponse authenticateAndRegister(RegistrationDto registrationDto, HttpServletRequest request, HttpServletResponse response) {
        RegistrationResponse registrationResponse = register(registrationDto);
        authenticateAndSaveContext(registrationDto, request, response);
        return registrationResponse;
    }

    public RegistrationResponse authenticateAndSignIn(RegistrationDto registrationDto, HttpServletRequest request, HttpServletResponse response) {
        log.debug("Authenticating user: {}", registrationDto.getUsername());
        authenticateAndSaveContext(registrationDto, request, response);
        log.info("User authenticated successfully: {}", registrationDto.getUsername());
        return new RegistrationResponse(registrationDto.getUsername());
    }

    private void authenticateAndSaveContext(RegistrationDto registrationDto, HttpServletRequest request, HttpServletResponse response) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(registrationDto.getUsername(), registrationDto.getPassword());

        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(context, request, response);
        log.debug("Security context saved for user: {}", registrationDto.getUsername());
    }
}