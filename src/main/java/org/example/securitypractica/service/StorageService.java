package org.example.securitypractica.service;

import io.minio.Result;
import io.minio.StatObjectResponse;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.securitypractica.config.ThreadProperties;
import org.example.securitypractica.dto.FileUploadRequest;
import org.example.securitypractica.dto.ResourceDto;
import org.example.securitypractica.dto.ResourceType;
import org.example.securitypractica.exception.AlreadyExistsException;
import org.example.securitypractica.exception.BadRequestException;
import org.example.securitypractica.exception.NotFoundException;
import org.example.securitypractica.exception.StorageException;
import org.example.securitypractica.infrastucture.MinioStorageClient;
import org.example.securitypractica.mapper.ResourceMapper;
import org.example.securitypractica.util.PathUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Slf4j
@Service
@RequiredArgsConstructor
public class StorageService {

    private final MinioStorageClient minioStorageClient;
    private final ZipService zipService;
    private final ResourceMapper resourceMapper;
    @Qualifier("storageExecutor")
    private final Executor storageExecutor;
    private final ThreadProperties threadProperties;

    public ResourceDto getResource(String path, Long userId) {
        String normalized = PathUtils.checkSecurity(path);
        String root = PathUtils.getUserRootPath(userId);
        String fullPath = root + normalized;

        if (normalized.isEmpty()) {
            return new ResourceDto("", "root", ResourceType.DIRECTORY);
        }

        if (fullPath.endsWith("/")) {
            if (minioStorageClient.isResourceExists(fullPath)) {
                return ResourceMapper.mapToDto(normalized, null, ResourceType.DIRECTORY);
            }
        } else {
            StatObjectResponse metadata = minioStorageClient.getMetadata(fullPath);
            if (metadata != null) {
                return ResourceMapper.mapToDto(normalized, metadata.size(), ResourceType.FILE);
            }

            if (minioStorageClient.isResourceExists(fullPath + "/")) {
                return ResourceMapper.mapToDto(normalized + "/", null, ResourceType.DIRECTORY);
            }
        }

        throw new NotFoundException("Resource not found: " + path);
    }

    public ResourceDto createDirectory(String path, Long userId) {
        String normalized = PathUtils.normalizeDirectoryPath(path);
        String fullPath = PathUtils.getUserRootPath(userId) + normalized;

        if (minioStorageClient.isResourceExists(fullPath)) {
            throw new AlreadyExistsException("Directory already exists");
        }
        validateParentExists(normalized, userId);
        minioStorageClient.createFolder(fullPath);

        return ResourceMapper.mapToDto(normalized, ResourceType.DIRECTORY);
    }

    public List<ResourceDto> uploadFiles(String path, List<MultipartFile> files, Long userId) {
        String normalizedPath = PathUtils.normalizeDirectoryPath(path);
        validateParentExists(normalizedPath, userId);
        String rootPath = PathUtils.getUserRootPath(userId);

        List<ResourceDto> totalResults = new ArrayList<>();

        int batchSize = threadProperties.getMaxFeatures();

        for (int i = 0; i < files.size(); i += batchSize) {
            List<MultipartFile> batch = files.subList(i, Math.min(i + batchSize, files.size()));
            List<CompletableFuture<ResourceDto>> futures = new ArrayList<>();

            for (MultipartFile file : batch) {
                if (file.getOriginalFilename() == null || file.getOriginalFilename().isBlank()) continue;

                futures.add(CompletableFuture.supplyAsync(() -> {
                            return uploadSingleFile(file, rootPath, normalizedPath);
                        }, storageExecutor)
                        .handle((dto, ex) -> {
                            if (ex != null) {
                                log.error("Failed to upload file: {}", file.getOriginalFilename(), ex);
                                throw new StorageException("Failed to upload file", (Exception) ex);
                            }
                            return dto;
                        }));
            }

            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
            for (CompletableFuture<ResourceDto> future : futures) {
                ResourceDto res = future.join();
                if (res != null) totalResults.add(res);
            }

            futures.clear();
        }

        return totalResults;
    }

    private ResourceDto uploadSingleFile(MultipartFile file, String rootPath, String normalizedPath) {
        try {
            String filename = file.getOriginalFilename();
            PathUtils.validatePathSafety(filename);
            String fullPath = rootPath + normalizedPath + filename;

            if (minioStorageClient.isResourceExists(fullPath)) {
                throw new AlreadyExistsException("File already exists: " + filename);
            }

            try (InputStream is = file.getInputStream()) {
                minioStorageClient.putFile(new FileUploadRequest(
                        fullPath,
                        is,
                        file.getSize(),
                        file.getContentType()
                ));
            }

            return ResourceMapper.mapToDto(normalizedPath + filename, file.getSize(), ResourceType.FILE);

        } catch (AlreadyExistsException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error during single file upload: {}", file.getOriginalFilename(), e);
            throw new StorageException("Failed to upload file", e);
        }
    }

    public List<ResourceDto> listItems(String path, Long userId) {
        String normalized = PathUtils.normalizeDirectoryPath(path);
        String fullPath = PathUtils.getUserRootPath(userId) + normalized;

        if (!normalized.isEmpty() && !minioStorageClient.isResourceExists(fullPath)) {
            throw new NotFoundException("Directory not found");
        }

        List<ResourceDto> dtos = new ArrayList<>();
        Iterable<Result<Item>> results = minioStorageClient.list(fullPath, false);
        for (Result<Item> result : results) {
            try {
                Item item = result.get();
                if (item.objectName().equals(fullPath)) continue;
                dtos.add(ResourceMapper.mapToResourceDto(item, userId));
            } catch (Exception e) {
                log.error("Error while getting listItems for user {} ", userId, e);
                throw new RuntimeException("ListItems error");
            }
        }
        return dtos;
    }

    public void deleteResource(String path, Long userId) {
        log.warn("User {} is deleting resource: {}", userId, path);

        String normalized = PathUtils.checkSecurity(path);
        String fullPath = PathUtils.getUserRootPath(userId) + normalized;

        if (!minioStorageClient.isResourceExists(fullPath)) {
            throw new NotFoundException("Not found");
        }

        if (fullPath.endsWith("/")) {

            Iterable<Result<Item>> items = minioStorageClient.list(fullPath, true);
            List<CompletableFuture<Void>> futures = new ArrayList<>(threadProperties.getMaxFeatures());

            for (Result<Item> result : items) {
                try {
                    String objectName = result.get().objectName();

                    futures.add(CompletableFuture.runAsync(() -> {
                        try {
                            minioStorageClient.delete(objectName);
                        } catch (Exception e) {
                            throw new RuntimeException("Failed to delete: " + objectName, e);
                        }
                    }, storageExecutor));

                    if (futures.size() >= threadProperties.getMaxFeatures()) {
                        waitBatch(futures);
                        futures.clear();
                    }

                } catch (Exception e) {
                    throw new StorageException("Failed to process item", e);
                }
            }

            waitBatch(futures);
        }

        minioStorageClient.delete(fullPath);
    }

    private void waitBatch(List<CompletableFuture<Void>> futures) {
        try {
            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
        } catch (CompletionException e) {
            throw new StorageException("Partial delete failure", (Exception) e.getCause());
        }
    }

    public ResourceDto move(String from, String to, Long userId) {
        String root = PathUtils.getUserRootPath(userId);
        String fullFrom = root + PathUtils.checkSecurity(from);
        String fullTo = root + PathUtils.checkSecurity(to);

        if (!minioStorageClient.isResourceExists(fullFrom)) throw new NotFoundException("Source not found");
        if (minioStorageClient.isResourceExists(fullTo)) throw new AlreadyExistsException("Target already exists");

        boolean isDirectory = fullFrom.endsWith("/");

        if (isDirectory) {
            moveDirectory(fullFrom, fullTo);
        } else {
            minioStorageClient.copy(fullFrom, fullTo);
            minioStorageClient.delete(fullFrom);
        }

        return getResource(to, userId);

    }

    public void moveDirectory(String fullFrom, String fullTo) {
        Iterable<Result<Item>> items = minioStorageClient.list(fullFrom, true);
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (Result<Item> result : items) {
            futures.add(CompletableFuture.runAsync(() -> {
                try {
                    String oldKey = result.get().objectName();
                    String newKey = fullTo + oldKey.substring(fullFrom.length());
                    minioStorageClient.copy(oldKey, newKey);
                    minioStorageClient.delete(oldKey);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to copy: " + e.getMessage(), e);
                }
            }, storageExecutor));
        }
        waitBatch(futures);
    }

    public List<ResourceDto> search(String query, Long userId) {
        String root = PathUtils.getUserRootPath(userId);
        String lowerQuery = query.toLowerCase();

        Iterable<Result<Item>> results = minioStorageClient.list(root, true);

        return StreamSupport.stream(results.spliterator(), true)
                .map(result -> {
                    try {
                        return result.get();
                    } catch (Exception e) {
                        log.error("Error getting item during search for user {}", userId, e);
                        return null;
                    }
                })
                .filter(item -> item != null)
                .filter(item -> {
                    String fileName = PathUtils.getFileNameFromPath(item.objectName());
                    return fileName.toLowerCase().contains(lowerQuery);
                })

                .map(item -> ResourceMapper.mapToResourceDto(item, userId))

                .collect(Collectors.toList());
    }

    public void downloadResource(String path, Long userId, OutputStream outputStream) {
        String fullPath = PathUtils.getUserRootPath(userId) + PathUtils.checkSecurity(path);
        if (fullPath.endsWith("/")) {
            zipService.archiveFolder(fullPath, outputStream);
        } else {
            try (InputStream is = minioStorageClient.getObject(fullPath)) {
                is.transferTo(outputStream);
            } catch (Exception e) {
                throw new RuntimeException("Download error", e);
            }
        }
    }

    public void checkResourceExists(String path, Long userId) {
        if (!minioStorageClient.isResourceExists(PathUtils.getUserRootPath(userId) + PathUtils.checkSecurity(path))) {
            throw new NotFoundException("Resource not found");
        }
    }


    private void validateParentExists(String path, Long userId) {
        String parent = PathUtils.getParentPath(path);
        if (!parent.isEmpty() && !minioStorageClient.isResourceExists(PathUtils.getUserRootPath(userId) + parent)) {
            throw new NotFoundException("Parent not found");
        }
    }
}