package org.example.securitypractica.controller.swagerInterface;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.securitypractica.dto.ResourceDto;

import java.security.Principal;
import java.util.List;

@Tag(name = "Сервис управления папок", description = "Управление папками в Minio")
public interface DirectoryApi {

    @Operation(
            summary = "Создание новой папки",
            description = "Создает пустую папку. Родительская папка должна существовать."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Папка успешно создана"),
            @ApiResponse(responseCode = "400", description = "Невалидный путь"),
            @ApiResponse(responseCode = "404", description = "Родительская папка не найдена"),
            @ApiResponse(responseCode = "409", description = "Папка уже существует")
    })
    ResourceDto createDirectory(
            @Parameter(description = "Путь к новой папке", example = "documents/")
            String path,
            @Parameter(hidden = true) Principal principal);


    @Operation(summary = "Просмотр содержимого папки", description = "Возвращает список файлов и папок по указанному пути.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список успешно получен"),
            @ApiResponse(responseCode = "404", description = "Папка не найдена")
    })
    List<ResourceDto> getDirectoryContent(String path, @Parameter(hidden = true) Principal principal);

}
