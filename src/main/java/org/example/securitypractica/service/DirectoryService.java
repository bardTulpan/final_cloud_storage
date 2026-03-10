package org.example.securitypractica.service;

import lombok.RequiredArgsConstructor;
import org.example.securitypractica.dto.ResourceDto;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DirectoryService {

    private final StorageService storageService;
    private final UserService userService;

    public ResourceDto createDirectory(Principal principal, String path) {
        Long userId = userService.getUserId(principal);
        return storageService.createDirectory(path, userId);
    }

    public List<ResourceDto> getDirectoryContent(Principal principal, String path) {
        Long userId = userService.getUserId(principal);
        return storageService.listItems(path, userId);
    }
}