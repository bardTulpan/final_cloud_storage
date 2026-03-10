package org.example.securitypractica.controller;

import lombok.RequiredArgsConstructor;
import org.example.securitypractica.controller.swagerInterface.DirectoryApi;
import org.example.securitypractica.dto.ResourceDto;
import org.example.securitypractica.service.DirectoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/directory")
@RequiredArgsConstructor
public class DirectoryController implements DirectoryApi {

    private final DirectoryService directoryService;

    @Override
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResourceDto createDirectory(@RequestParam String path, Principal principal) {
        return directoryService.createDirectory(principal, path);
    }

    @Override
    @GetMapping
    public List<ResourceDto> getDirectoryContent(@RequestParam(required = false, defaultValue = "") String path, Principal principal) {
        return directoryService.getDirectoryContent(principal, path);
    }
}