package org.example.securitypractica.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.upload")
@Component
public class FileValidationProperties {
    private int maxFilesCount;
}
