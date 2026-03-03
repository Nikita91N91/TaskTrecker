package com.blk.tasktracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.blk.tasktracker.dto.request.TaskRequestDto;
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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;


@WebMvcTest(TaskController.class)
@Import(ValidationAutoConfiguration.class)
public class TaskControllerUpdateTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    private static final String BASE_URL = "/api/tasks";
    private String taskId;
    private TaskRequestDto validRequest;
    private TaskResponseDto updatedResponse;

    @BeforeEach
    void setUp() {
        taskId = "507f1f77bcf86cd799439011";

        validRequest = TaskRequestDto.builder()
            .title("Обновленный заголовок")
            .description("Обновленное описание")
            .build();

        updatedResponse = TaskResponseDto.builder()
            .id(taskId)
            .title("Обновленный заголовок")
            .description("Обновленное описание")
            .taskStatus(TaskStatus.TODO)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    @Test
    void updateTask_ShouldReturn200_WhenValidRequest() throws Exception {
        // Arrange
        when(taskService.updateTask(any(String.class), any(TaskRequestDto.class)))
            .thenReturn(updatedResponse);

        // Act & Assert
        mockMvc.perform(put(BASE_URL + "/{id}", taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(taskId.toString()))
            .andExpect(jsonPath("$.title").value("Обновленный заголовок"))
            .andExpect(jsonPath("$.description").value("Обновленное описание"));
    }

    @Test
    void updateTask_ShouldReturn404_WhenTaskNotFound() throws Exception {
        // Arrange
        when(taskService.updateTask(any(String.class), any(TaskRequestDto.class)))
            .thenThrow(new TaskNotFoundException("Задача не найдена с ID: " + taskId));

        // Act & Assert
        mockMvc.perform(put(BASE_URL + "/{id}", taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errorMessage").value("Задача не найдена с ID: " + taskId));
    }

    @Test
    void updateTask_ShouldReturn400_WhenTitleAlreadyExists() throws Exception {
        // Arrange
        when(taskService.updateTask(any(String.class), any(TaskRequestDto.class)))
            .thenThrow(new BadRequestException("Задача с таким названием уже существует"));

        // Act & Assert
        mockMvc.perform(put(BASE_URL + "/{id}", taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errorMessage").value("Задача с таким названием уже существует"));
    }

}