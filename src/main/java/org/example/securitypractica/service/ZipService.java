package org.example.securitypractica.service;

import io.minio.Result;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.securitypractica.infrastucture.MinioStorageClient;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class ZipService {

    private final MinioStorageClient minioStorageClient;

    public void archiveFolder(String sourcePath, OutputStream outputStream) {
        log.debug("Starting archive for folder: {}", sourcePath);
        try (ZipOutputStream zos = new ZipOutputStream(outputStream)) {
            Iterable<Result<Item>> results = minioStorageClient.list(sourcePath, true);

            boolean hasEntries = false;
            for (Result<Item> result : results) {
                Item item = result.get();
                if (item.isDir()) continue;

                hasEntries = true;
                String entryName = item.objectName().substring(sourcePath.length());
                ZipEntry zipEntry = new ZipEntry(entryName);
                zos.putNextEntry(zipEntry);

                log.debug("Adding entry to zip: {}", entryName);
                try (InputStream inputStream = minioStorageClient.getStream(item.objectName())) {
                    inputStream.transferTo(zos);
                }
                zos.closeEntry();
            }

            if (!hasEntries) {
                log.warn("Folder is empty, nothing to archive: {}", sourcePath);
                throw new RuntimeException("Folder is empty, nothing to archive");
            }

            zos.finish();
            log.info("Folder archived successfully: {}", sourcePath);
        } catch (Exception e) {
            log.error("Error while creating zip archive for {}: {}", sourcePath, e.getMessage(), e);
            throw new RuntimeException("Error while creating zip archive: " + e.getMessage(), e);
        }
    }
}