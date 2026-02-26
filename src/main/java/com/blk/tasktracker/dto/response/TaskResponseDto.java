package com.blk.tasktracker.dto.response;

import com.blk.tasktracker.model.enums.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;


@Builder
public record TaskResponseDto(

    @NotNull
    UUID id,

    @Schema(description = "Название задачи", example = "Чтение")
    @NotBlank(message = "Название задачи обязательно")
    String title,

    @Schema(description = "Описание задачи", example = "Прочитать книгу по информатике")
    @NotBlank(message = "Описание задачи обязательно")
    String description,

    @NotNull
    TaskStatus taskStatus,

    @NotNull
    LocalDateTime createdAt,

    @NotNull
    LocalDateTime updatedAt
) {

}
