package org.example.securitypractica.service;

import lombok.AllArgsConstructor;
import org.example.securitypractica.config.FileValidationProperties;
import org.example.securitypractica.dto.ResourceDto;
import org.example.securitypractica.exception.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@AllArgsConstructor
public class UserFileService {

    public final StorageService storageService;
    public final FileValidationProperties fileProperties;

    public List<ResourceDto> upload(String path, List<MultipartFile> files, Long userId) {
        if (files == null || files.isEmpty()) {
            throw new BadRequestException("No files selected for upload");
        }

        if (files.size() > fileProperties.getMaxFilesCount()) {
            throw new BadRequestException("Too many files for upload");
        }
        return storageService.uploadFiles(path, files, userId);
    }
}
