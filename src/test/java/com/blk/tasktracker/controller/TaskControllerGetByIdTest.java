package com.blk.tasktracker.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.exception.TaskNotFoundException;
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
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TaskController.class)
@Import(ValidationAutoConfiguration.class)
public class TaskControllerGetByIdTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    private static final String BASE_URL = "/api/tasks";
    private String taskId;
    private TaskResponseDto taskResponse;

    @BeforeEach
    void setUp() {
        taskId = "507f1f77bcf86cd799439011";

        taskResponse = TaskResponseDto.builder()
            .id(taskId)
            .title("Тестовая задача")
            .description("Тестовое описание")
            .taskStatus(TaskStatus.TODO)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    @Test
    void getTaskById_ShouldReturn200_WhenTaskExists() throws Exception {
        // Arrange
        when(taskService.getTaskById(taskId)).thenReturn(taskResponse);

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/{id}", taskId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(taskId.toString()))
            .andExpect(jsonPath("$.title").value("Тестовая задача"))
            .andExpect(jsonPath("$.description").value("Тестовое описание"))
            .andExpect(jsonPath("$.taskStatus").value("TODO"));
    }

    @Test
    void getTaskById_ShouldReturn404_WhenTaskNotFound() throws Exception {
        // Arrange
        when(taskService.getTaskById(taskId))
            .thenThrow(new TaskNotFoundException("Задача не найдена с ID: " + taskId));

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/{id}", taskId))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errorMessage").value("Задача не найдена с ID: " + taskId));
    }
}
