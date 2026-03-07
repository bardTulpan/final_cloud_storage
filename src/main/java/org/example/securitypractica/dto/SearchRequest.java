package org.example.securitypractica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SearchRequest {
    @NotBlank(message = "Запрос не может быть пустым")
    @Size(min = 2, max = 15, message = "Длина запроса должна быть от 2 до 15 символов")
    private String query;
}