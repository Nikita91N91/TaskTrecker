package com.blk.tasktracker.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.model.enums.TaskStatus;
import com.blk.tasktracker.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;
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
public class TaskControllerGetAllTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    private static final String BASE_URL = "/api/tasks";
    private List<TaskResponseDto> taskList;
    private String taskId1;
    private String taskId2;

    @BeforeEach
    void setUp() {
        taskId1 = "507f1f77bcf86cd799439011";
        taskId2 = "507f1f77bcf86cd799439012";

        TaskResponseDto task1 = TaskResponseDto.builder()
            .id(taskId1)
            .title("Задача 1")
            .description("Описание 1")
            .taskStatus(TaskStatus.TODO)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();

        TaskResponseDto task2 = TaskResponseDto.builder()
            .id(taskId2)
            .title("Задача 2")
            .description("Описание 2")
            .taskStatus(TaskStatus.IN_PROGRESS)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();

        taskList = List.of(task1, task2);
    }

    @Test
    void getAllTasks_ShouldReturn200_WithListOfTasks() throws Exception {
        // Arrange
        when(taskService.getAllTasks()).thenReturn(taskList);

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/getAll"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").value(taskId1.toString()))
            .andExpect(jsonPath("$[0].title").value("Задача 1"))
            .andExpect(jsonPath("$[0].taskStatus").value("TODO"))
            .andExpect(jsonPath("$[1].id").value(taskId2.toString()))
            .andExpect(jsonPath("$[1].title").value("Задача 2"))
            .andExpect(jsonPath("$[1].taskStatus").value("IN_PROGRESS"));
    }

    @Test
    void getAllTasks_ShouldReturn200_WithEmptyList() throws Exception {
        // Arrange
        when(taskService.getAllTasks()).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get(BASE_URL + "/getAll"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }
}