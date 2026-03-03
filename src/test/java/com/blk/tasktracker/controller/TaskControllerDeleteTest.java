package com.blk.tasktracker.controller;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.blk.tasktracker.exception.TaskNotFoundException;
import com.blk.tasktracker.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
public class TaskControllerDeleteTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    private static final String BASE_URL = "/api/tasks";
    private String taskId;

    @BeforeEach
    void setUp() {
        taskId = "507f1f77bcf86cd799439011";
    }

    @Test
    void deleteTask_ShouldReturn204_WhenTaskExists() throws Exception {
        // Arrange
        doNothing().when(taskService).deleteTask(taskId);

        // Act & Assert
        mockMvc.perform(delete(BASE_URL + "/{id}", taskId))
            .andExpect(status().isNoContent());
    }

    @Test
    void deleteTask_ShouldReturn404_WhenTaskNotFound() throws Exception {
        // Arrange
        doThrow(new TaskNotFoundException("Задача не найдена с ID: " + taskId))
            .when(taskService).deleteTask(taskId);

        // Act & Assert
        mockMvc.perform(delete(BASE_URL + "/{id}", taskId))
            .andExpect(status().isNotFound());
    }
}