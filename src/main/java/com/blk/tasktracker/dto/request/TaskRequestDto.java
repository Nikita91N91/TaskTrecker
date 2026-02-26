package com.blk.tasktracker.dto.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record TaskRequestDto(

    @Schema(description = "Название задачи", example = "Чтение")
    @NotBlank(message = "Название задачи обязательно")
    String title,

    @Schema(description = "Описание задачи", example = "Прочитать книгу по информатике")
    @NotBlank(message = "Описание задачи обязательно")
    String description
) {

}
