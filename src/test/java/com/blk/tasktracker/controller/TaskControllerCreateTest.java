package com.blk.tasktracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.blk.tasktracker.dto.request.TaskRequestDto;
import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.exception.BadRequestException;
import com.blk.tasktracker.model.enums.TaskStatus;
import com.blk.tasktracker.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TaskController.class)
@Import(ValidationAutoConfiguration.class)
public class TaskControllerCreateTest {

    @Autowired
    private MockMvc mockMvc;  // Для отправки HTTP запросов

    @Autowired
    private ObjectMapper objectMapper;  // Для конвертации объектов в JSON

    @MockBean  // Мокаем сервис - он не должен реально вызываться
    private TaskService taskService;

    private static final String BASE_URL = "/api/tasks";
    private TaskRequestDto validRequest;
    private TaskResponseDto validResponse;
    private String taskId;

    @BeforeEach
    void setUp() {
        taskId = "507f1f77bcf86cd799439011";

        // Создаем валидный запрос
        validRequest = TaskRequestDto.builder()
            .title("Тестовая задача")
            .description("Тестовое описание")
            .build();

        // Создаем ожидаемый ответ
        validResponse = TaskResponseDto.builder()
            .id(taskId)
            .title("Тестовая задача")
            .description("Тестовое описание")
            .taskStatus(TaskStatus.TODO)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    @Test
    void createTask_ShouldReturn201_WhenValidRequest() throws Exception {
        // Arrange
        when(taskService.createTask(any(TaskRequestDto.class))).thenReturn(validResponse);

        // Act & Assert
        mockMvc.perform(post(BASE_URL + "/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))  // Конвертируем request в JSON
            .andExpect(status().isCreated())  // Проверяем статус 201
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(taskId.toString()))
            .andExpect(jsonPath("$.title").value("Тестовая задача"))
            .andExpect(jsonPath("$.description").value("Тестовое описание"))
            .andExpect(jsonPath("$.taskStatus").value("TODO"))
            .andExpect(jsonPath("$.createdAt").exists())  // Проверяем, что поле есть
            .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    void createTask_ShouldReturn400_WhenTitleAlreadyExists() throws Exception {
        // Arrange
        when(taskService.createTask(any(TaskRequestDto.class)))
            .thenThrow(
                new BadRequestException("Задача с названием 'Тестовая задача' уже существует"));

        // Act & Assert
        mockMvc.perform(post(BASE_URL + "/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errorMessage").value(
                "Задача с названием 'Тестовая задача' уже существует"));
    }
}

