package org.example.securitypractica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.io.InputStream;

@Getter
@Setter
@AllArgsConstructor
public class FileUploadRequest {

    private String objectName;
    private InputStream inputStream;
    private long side;
    private String contentType;
}
