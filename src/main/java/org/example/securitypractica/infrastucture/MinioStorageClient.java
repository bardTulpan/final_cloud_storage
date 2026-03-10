package org.example.securitypractica.infrastucture;

import io.minio.*;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.MinioException;
import io.minio.messages.Item;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.securitypractica.config.MinioProperties;
import org.example.securitypractica.dto.FileUploadRequest;
import org.example.securitypractica.entity.MinioErrorCode;
import org.example.securitypractica.exception.StorageException;
import org.springframework.stereotype.Repository;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@Repository
@AllArgsConstructor
@Slf4j
public class MinioStorageClient {

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    public boolean isResourceExists(String path) {
        try {
            log.debug("Checking existence of resource: {}", path);
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(path)
                            .build()
            );
            log.debug("Resource exists: {}", path);
            return true;
        } catch (ErrorResponseException e) {
            MinioErrorCode errorCode = MinioErrorCode.fromCode(e.errorResponse().code());

            if (errorCode == MinioErrorCode.NO_SUCH_KEY) {
                return false;
            }
            log.error("MinIO stat error for path: {}", path, e);
            throw new StorageException("MinIO stat error for path: " + path, e);
        } catch (MinioException e) {
            log.error("MinIO error for path: {}", path, e);
            throw new StorageException("MinIO error for path: " + path, e);
        } catch (Exception e) {
            log.error("Unexpected error checking existence: {}", path, e);
            throw new StorageException("Unexpected error checking existence: " + path, e);
        }
    }

    public Iterable<Result<Item>> list(String prefix, boolean recursive) {
        log.debug("Listing objects with prefix '{}' recursive={}", prefix, recursive);
        return minioClient.listObjects(
                ListObjectsArgs.builder()
                        .bucket(minioProperties.getBucketName())
                        .prefix(prefix)
                        .recursive(recursive)
                        .build()
        );
    }

    public void createFolder(String path) {
        try {
            log.debug("Creating folder at path: {}", path);
            InputStream emptyStream = new ByteArrayInputStream(new byte[0]);
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(path)
                            .stream(emptyStream, 0, minioProperties.getDefaultPartSize())
                            .build()
            );
            log.info("Folder created: {}", path);
        } catch (Exception e) {
            log.error("Failed to create folder: {}", path, e);
            throw new RuntimeException("Failed to create folder", e);
        }
    }

    public void putFile(FileUploadRequest fileUploadRequest) {
        try {
            log.debug("Uploading file: {}", fileUploadRequest.getObjectName());
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(fileUploadRequest.getObjectName())
                            .stream(fileUploadRequest.getInputStream(),
                                    fileUploadRequest.getSide(),
                                    minioProperties.getDefaultPartSize())
                            .contentType(fileUploadRequest.getContentType())
                            .build()
            );
            log.info("File uploaded: {}", fileUploadRequest.getObjectName());
        } catch (Exception e) {
            log.error("MinIO upload error: {}", fileUploadRequest.getObjectName(), e);
            throw new RuntimeException("MinIO upload error", e);
        }
    }

    public InputStream getObject(String path) {
        try {
            log.debug("Downloading object: {}", path);
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(path)
                            .build()
            );
        } catch (Exception e) {
            log.error("MinIO download error: {}", path, e);
            throw new RuntimeException("MinIO download error", e);
        }
    }

    public void copy(String sourcePath, String destinationPath) {
        try {
            log.debug("Copying object from {} to {}", sourcePath, destinationPath);
            minioClient.copyObject(
                    CopyObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(destinationPath)
                            .source(CopySource.builder()
                                    .bucket(minioProperties.getBucketName())
                                    .object(sourcePath)
                                    .build())
                            .build()
            );
            log.info("Object copied from {} to {}", sourcePath, destinationPath);
        } catch (Exception e) {
            log.error("MinIO copy error from {} to {}", sourcePath, destinationPath, e);
            throw new RuntimeException("MinIO copy error", e);
        }
    }

    public void delete(String path) {
        try {
            log.debug("Deleting object: {}", path);
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(path)
                            .build());
            log.info("Object deleted: {}", path);
        } catch (Exception e) {
            log.error("MinIO delete error: {}", path, e);
            throw new RuntimeException("MinIO delete error", e);
        }
    }

    public StatObjectResponse getMetadata(String path) {
        try {
            log.debug("Getting metadata for: {}", path);
            return minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(path)
                            .build()
            );
        } catch (Exception e) {
            log.warn("Failed to get metadata for: {}", path, e);
            return null;
        }
    }

    public InputStream getStream(String objectName) {
        try {
            log.debug("Getting stream for object: {}", objectName);
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(objectName)
                            .build());
        } catch (Exception e) {
            log.error("Failed to get stream from MinIO: {}", objectName, e);
            throw new StorageException("Failed to get stream from MinIO", e);
        }
    }

}