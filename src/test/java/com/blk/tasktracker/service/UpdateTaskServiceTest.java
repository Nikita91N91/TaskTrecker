package com.blk.tasktracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blk.tasktracker.dto.request.TaskRequestDto;
import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.exception.BadRequestException;
import com.blk.tasktracker.exception.TaskNotFoundException;
import com.blk.tasktracker.mapper.TaskMapper;
import com.blk.tasktracker.model.Task;
import com.blk.tasktracker.model.enums.TaskStatus;
import com.blk.tasktracker.repository.TaskRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UpdateTaskServiceTest {

    private static final String OLD_TITLE = "Старый заголовок";
    private static final String NEW_TITLE = "Новый заголовок";
    private static final String DESCRIPTION = "Описание";

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskServiceIml taskService;

    private String taskId;
    private Task existingTask;
    private TaskRequestDto updateRequest;
    private Task updatedTask;
    private TaskResponseDto response;

    @BeforeEach
    void setUp() {
        taskId = "507f1f77bcf86cd799439011";

        existingTask = Task.builder()
            .id(taskId)
            .title(OLD_TITLE)
            .description(DESCRIPTION)
            .taskStatus(TaskStatus.TODO)
            .build();

        updateRequest = TaskRequestDto.builder()
            .title(NEW_TITLE)
            .description(DESCRIPTION)
            .build();

        updatedTask = Task.builder()
            .id(taskId)
            .title(NEW_TITLE)
            .description(DESCRIPTION)
            .taskStatus(TaskStatus.TODO)
            .build();

        response = TaskResponseDto.builder()
            .id(taskId)
            .title(NEW_TITLE)
            .description(DESCRIPTION)
            .taskStatus(TaskStatus.TODO)
            .build();
    }

    @Test
    void updateTask_ShouldUpdate_WhenValidRequest() {
        // Arrange
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(existingTask));
        when(taskRepository.existsByTitleAndIdNot(NEW_TITLE, taskId)).thenReturn(false);
        when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);
        when(taskMapper.toTaskResponseDto(updatedTask)).thenReturn(response);

        // Act
        TaskResponseDto result = taskService.updateTask(taskId, updateRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.title()).isEqualTo(NEW_TITLE);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void updateTask_ShouldThrowException_WhenTaskNotFound() {
        // Arrange
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.updateTask(taskId, updateRequest))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessageContaining("не найдена");

        verify(taskRepository, never()).save(any());
    }

    @Test
    void updateTask_ShouldThrowException_WhenTitleAlreadyExists() {
        // Arrange
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(existingTask));
        when(taskRepository.existsByTitleAndIdNot(NEW_TITLE, taskId)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> taskService.updateTask(taskId, updateRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("уже существует");

        verify(taskRepository, never()).save(any());
    }
}