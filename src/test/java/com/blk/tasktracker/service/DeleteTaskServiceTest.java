package com.blk.tasktracker.service;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blk.tasktracker.dto.request.TaskRequestDto;
import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.exception.TaskNotFoundException;
import com.blk.tasktracker.mapper.TaskMapper;
import com.blk.tasktracker.model.Task;
import com.blk.tasktracker.repository.TaskRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class DeleteTaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskServiceIml taskService;

    private String taskId;

    @BeforeEach
    void setUp() {
        taskId = "507f1f77bcf86cd799439011";
    }

    @Test
    void deleteTask_ShouldDelete_WhenExists(){
        // Arrange
        when(taskRepository.existsById(taskId)).thenReturn(true);
        doNothing().when(taskRepository).deleteById(taskId);

        // Act
        taskService.deleteTask(taskId);

        // Assert
        verify(taskRepository).deleteById(taskId);
    }

    @Test
    void deleteTask_ShouldThrowException_WhenTaskNotFound() {
        // Arrange
        when(taskRepository.existsById(taskId)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> taskService.deleteTask(taskId))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessageContaining("не найдена");

        verify(taskRepository, never()).deleteById(any());
    }

}
