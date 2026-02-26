package com.blk.tasktracker.util.taskApiResponses;

import com.blk.tasktracker.exception.handler.ErrorResponseDto;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "Успешное получение данных"),
    @ApiResponse(responseCode = "201", description = "Задача успешно создана"),
    @ApiResponse(responseCode = "400", description = "Неверные данные запроса",
        content = {@Content(schema = @Schema(implementation = ErrorResponseDto.class))}),
    @ApiResponse(responseCode = "404", description = "Данные не найдены",
        content = {@Content(schema = @Schema(implementation = ErrorResponseDto.class))}),
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
        content = {@Content(schema = @Schema(implementation = ErrorResponseDto.class))}),
})
public @interface TaskApiResponses {
}
