package org.example.securitypractica.controller;

import lombok.RequiredArgsConstructor;
import org.example.securitypractica.controller.swagerInterface.ResourceApi;
import org.example.securitypractica.dto.ResourceDto;
import org.example.securitypractica.dto.SearchRequest;
import org.example.securitypractica.service.ResourceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/resource")
@RequiredArgsConstructor
public class ResourceController implements ResourceApi {

    private final ResourceService resourceService;

    @Override
    @GetMapping
    public ResourceDto getResource(
            @RequestParam String path,
            Principal principal
    ) {
        return resourceService.getResource(principal, path);
    }

    @Override
    @PutMapping("/move")
    public ResourceDto move(
            @RequestParam String from,
            @RequestParam String to,
            Principal principal
    ) {
        return resourceService.moveResource(principal, from, to);
    }

    @Override
    @GetMapping("/search")
    public List<ResourceDto> search(
            @ModelAttribute SearchRequest request,
            Principal principal
    ) {
        return resourceService.searchResources(principal, request.getQuery());
    }

    @Override
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public List<ResourceDto> uploadFiles(
            @RequestParam(required = false, defaultValue = "") String path,
            @RequestPart("files") List<MultipartFile> files,
            Principal principal
    ) {
        return resourceService.uploadFiles(principal, path, files);
    }

    @Override
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @RequestParam String path,
            Principal principal
    ) {
        resourceService.deleteResource(principal, path);
    }

    @Override
    @GetMapping("/download")
    public ResponseEntity<StreamingResponseBody> downloadResource(
            @RequestParam String path,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return resourceService.downloadResource(userDetails, path);
    }
}