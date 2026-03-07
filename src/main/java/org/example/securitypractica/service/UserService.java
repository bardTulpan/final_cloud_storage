package org.example.securitypractica.service;

import lombok.RequiredArgsConstructor;
import org.example.securitypractica.entity.User;
import org.example.securitypractica.exception.NotFoundException;
import org.example.securitypractica.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.security.Principal;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found: " + username));
    }

    public Long getUserId(Principal principal) {
        return findByUsername(principal.getName()).getId();
    }

}