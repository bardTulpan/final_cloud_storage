package org.example.securitypractica.service;

import lombok.RequiredArgsConstructor;
import org.example.securitypractica.config.ResourceProperties;
import org.example.securitypractica.dto.ResourceDto;
import org.example.securitypractica.util.PathUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private final StorageService storageService;
    private final UserService userService;
    private final UserFileService userFileService;
    private final ResourceProperties resourceProperties;

    public ResourceDto getResource(Principal principal, String path) {
        Long userId = userService.getUserId(principal);
        return storageService.getResource(path, userId);
    }

    public ResourceDto moveResource(Principal principal, String from, String to) {
        Long userId = userService.getUserId(principal);
        return storageService.move(from, to, userId);
    }

    public List<ResourceDto> searchResources(Principal principal, String query) {
        Long userId = userService.getUserId(principal);
        return storageService.search(query, userId);
    }

    public List<ResourceDto> uploadFiles(Principal principal, String path, List<MultipartFile> files) {
        Long userId = userService.getUserId(principal);
        return userFileService.upload(path, files, userId);
    }

    public void deleteResource(Principal principal, String path) {
        Long userId = userService.getUserId(principal);
        storageService.deleteResource(path, userId);
    }

    public ResponseEntity<StreamingResponseBody> downloadResource(UserDetails userDetails, String path) {
        Long userId = userService.findByUsername(userDetails.getUsername()).getId();

        storageService.checkResourceExists(path, userId);

        String fileName = PathUtils.determineFileName(path);
        String encodedFileName = UriUtils.encode(fileName, StandardCharsets.UTF_8);

        String contentDisposition = String.format(resourceProperties.getContentDisposition(), encodedFileName);
        MediaType mediaType = MediaType.parseMediaType(resourceProperties.getContentType());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .contentType(mediaType)
                .body(outputStream -> storageService.downloadResource(path, userId, outputStream));
    }
}