package com.blk.tasktracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.exception.TaskNotFoundException;
import com.blk.tasktracker.mapper.TaskMapper;
import com.blk.tasktracker.model.Task;
import com.blk.tasktracker.model.enums.TaskStatus;
import com.blk.tasktracker.repository.TaskRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class GetTaskServiceTest {

    private static final String TITLE = "Тестовая задача";
    private static final String DESCRIPTION = "Описание";

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskServiceIml taskService;

    private String taskId;
    private Task task;
    private TaskResponseDto response;

    @BeforeEach
    void setUp() {
        taskId = "507f1f77bcf86cd799439011";
        task = Task.builder()
            .id(taskId)
            .title(TITLE)
            .description(DESCRIPTION)
            .taskStatus(TaskStatus.TODO)
            .build();

        response = TaskResponseDto.builder()
            .id(taskId)
            .title(TITLE)
            .description(DESCRIPTION)
            .taskStatus(TaskStatus.TODO)
            .build();
    }

    @Test
    void getTaskById_ShouldReturnTask_WhenExists() {
        // Arrange
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskMapper.toTaskResponseDto(task)).thenReturn(response);

        // Act
        TaskResponseDto result = taskService.getTaskById(taskId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(taskId);
        assertThat(result.title()).isEqualTo(TITLE);
    }

    @Test
    void getTaskById_ShouldThrowException_WhenNotFound() {
        // Arrange
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.getTaskById(taskId))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessageContaining("не найдена");
    }

    @Test
    void getAllTasks_ShouldReturnList_WhenTasksExist() {
        // Arrange
        Task task2 = Task.builder()
            .id("507f1f77bcf86cd799439012")
            .title("Другая задача")
            .description("Другое описание")
            .taskStatus(TaskStatus.IN_PROGRESS)
            .build();

        List<Task> tasks = List.of(task, task2);

        when(taskRepository.findAll()).thenReturn(tasks);
        when(taskMapper.toTaskResponseDto(task)).thenReturn(response);
        when(taskMapper.toTaskResponseDto(task2)).thenReturn(
            TaskResponseDto.builder()
                .id(task2.getId())
                .title(task2.getTitle())
                .description(task2.getDescription())
                .taskStatus(task2.getTaskStatus())
                .build()
        );

        // Act
        List<TaskResponseDto> result = taskService.getAllTasks();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(2);
    }

    @Test
    void getAllTasks_ShouldReturnEmptyList_WhenNoTasks() {
        // Arrange
        when(taskRepository.findAll()).thenReturn(List.of());

        // Act
        List<TaskResponseDto> result = taskService.getAllTasks();

        // Assert
        assertThat(result).isEmpty();
    }
}
