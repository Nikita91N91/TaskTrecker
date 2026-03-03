package com.blk.tasktracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.exception.BadRequestException;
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
public class TaskControllerUpdateStatusTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    private static final String BASE_URL = "/api/tasks";
    private String taskId;
    private TaskResponseDto response;

    @BeforeEach
    void setUp() {
        taskId = "507f1f77bcf86cd799439011";

        response = TaskResponseDto.builder()
            .id(taskId)
            .title("Тестовая задача")
            .description("Тестовое описание")
            .taskStatus(TaskStatus.IN_PROGRESS)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    @Test
    void updateTaskStatus_ShouldReturn200_WhenValidTransition() throws Exception {
        // Arrange
        when(taskService.updateTaskStatus(any(String.class), any(TaskStatus.class)))
            .thenReturn(response);

        // Act & Assert
        mockMvc.perform(patch(BASE_URL + "/{id}/status", taskId)
                .param("status", "IN_PROGRESS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(taskId.toString()))
            .andExpect(jsonPath("$.taskStatus").value("IN_PROGRESS"));
    }

    @Test
    void updateTaskStatus_ShouldReturn404_WhenTaskNotFound() throws Exception {
        // Arrange
        when(taskService.updateTaskStatus(any(String.class), any(TaskStatus.class)))
            .thenThrow(new TaskNotFoundException("Задача не найдена с ID: " + taskId));

        // Act & Assert
        mockMvc.perform(patch(BASE_URL + "/{id}/status", taskId)
                .param("status", "IN_PROGRESS"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errorMessage").value("Задача не найдена с ID: " + taskId));
    }

    @Test
    void updateTaskStatus_ShouldReturn400_WhenInvalidTransition() throws Exception {
        // Arrange
        when(taskService.updateTaskStatus(any(String.class), any(TaskStatus.class)))
            .thenThrow(new BadRequestException("Нельзя изменить выполненную задачу"));

        // Act & Assert
        mockMvc.perform(patch(BASE_URL + "/{id}/status", taskId)
                .param("status", "DONE"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errorMessage").value("Нельзя изменить выполненную задачу"));
    }

    @Test
    void updateTaskStatus_ShouldReturn400_WhenInvalidStatusParameter() throws Exception {
        // Act & Assert
        mockMvc.perform(patch(BASE_URL + "/{id}/status", taskId)
                .param("status", "INVALID_STATUS"))
            .andExpect(status().isBadRequest());
    }
}
