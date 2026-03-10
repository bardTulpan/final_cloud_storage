package org.example.securitypractica.controller.swagerInterface;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.securitypractica.dto.ResourceDto;
import org.example.securitypractica.dto.SearchRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.security.Principal;
import java.util.List;

@Tag(
        name = "Сервис управления файлов",
        description = "Операции с файлами: загрузка, удаление, перемещение и поиск"
)
public interface ResourceApi {

    @Operation(
            summary = "Получить информацию о ресурсе",
            description = "Возвращает метаданные файла или папки по заданному пути."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Информация успешно получена"),
            @ApiResponse(responseCode = "404", description = "Ресурс не найден")
    })
    ResourceDto getResource(
            @Parameter(description = "Путь к ресурсу", example = "documents/report.pdf")
            String path,
            @Parameter(hidden = true)
            Principal principal
    );


    @Operation(
            summary = "Перемещение или переименование",
            description = "Переносит файл или папку по новому пути."
    )
    ResourceDto move(
            @Parameter(description = "Исходный путь")
            String from,
            @Parameter(description = "Новый путь")
            String to,
            @Parameter(hidden = true)
            Principal principal
    );


    @Operation(
            summary = "Поиск",
            description = "Глобальный поиск файлов и папок по части имени."
    )
    List<ResourceDto> search(
            SearchRequest request,
            @Parameter(hidden = true)
            Principal principal
    );


    @Operation(
            summary = "Загрузка файлов",
            description = "Позволяет загрузить один или несколько файлов."
    )
    List<ResourceDto> uploadFiles(
            @Parameter(description = "Путь загрузки", example = "documents/")
            String path,
            @Parameter(description = "Список файлов")
            List<MultipartFile> files,
            @Parameter(hidden = true)
            Principal principal
    );


    @Operation(
            summary = "Удаление",
            description = "Удаляет файл или папку рекурсивно."
    )
    void delete(
            @Parameter(description = "Путь к ресурсу")
            String path,
            @Parameter(hidden = true)
            Principal principal
    );


    @Operation(
            summary = "Скачивание",
            description = "Скачивает файл или папку (ZIP-архив)."
    )
    @ApiResponse(responseCode = "200", description = "Файл успешно отправлен")
    ResponseEntity<StreamingResponseBody> downloadResource(
            @Parameter(description = "Путь к ресурсу")
            String path,
            @Parameter(hidden = true)
            UserDetails userDetails
    );
}