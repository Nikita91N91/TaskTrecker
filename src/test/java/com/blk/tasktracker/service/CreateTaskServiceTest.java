package com.blk.tasktracker.service;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blk.tasktracker.dto.request.TaskRequestDto;
import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.exception.BadRequestException;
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
public class CreateTaskServiceTest {

    private static final String VALID_TITLE = "Тестовая задача";
    private static final String INVALID_TITLE = "AB";
    private static final String VALID_DESCRIPTION = "Описание";
    private static final String ERROR_TITLE_TOO_SHORT = "минимум 3 символа";

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskServiceIml taskService;

    private TaskRequestDto validRequest;
    private Task task;
    private TaskResponseDto response;
    private String taskId;

    @BeforeEach
    void setUp() {
        taskId = "507f1f77bcf86cd799439011";
        validRequest = TaskRequestDto.builder()
            .title(VALID_TITLE)
            .description(VALID_DESCRIPTION)
            .build();

        task = Task.builder()
            .id(taskId)
            .title(VALID_TITLE)
            .description(VALID_DESCRIPTION)
            .build();

        response = TaskResponseDto.builder()
            .id(taskId)
            .title(VALID_TITLE)
            .description(VALID_DESCRIPTION)
            .build();
    }

    @Test
    void createTask_ShouldReturnResponse_WhenValidRequest() {
        // Arrange
        when(taskRepository.existsByTitle(validRequest.title())).thenReturn(false);
        when(taskMapper.toTask(validRequest)).thenReturn(task);
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        when(taskMapper.toTaskResponseDto(task)).thenReturn(response);

        // Act
        TaskResponseDto result = taskService.createTask(validRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.title()).isEqualTo(validRequest.title());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void createTask_ShouldThrowException_WhenTitleTooShort() {
        // Arrange
        TaskRequestDto invalidRequest = TaskRequestDto.builder()
            .title(INVALID_TITLE)  // меньше 3 символов
            .description(VALID_DESCRIPTION)
            .build();

        // Act & Assert
        assertThatThrownBy(() -> taskService.createTask(invalidRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining(ERROR_TITLE_TOO_SHORT);

        verify(taskRepository, never()).save(any());
    }

    @Test
    void createTask_ShouldThrowException_WhenTitleTooLong() {
        // Arrange
        String longTitle = VALID_TITLE.repeat(101);
        TaskRequestDto invalidRequest = TaskRequestDto.builder()
            .title(longTitle)
            .description(VALID_DESCRIPTION)
            .build();

        // Act & Assert
        assertThatThrownBy(() -> taskService.createTask(invalidRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("не должно превышать 100 символов");
    }

    @Test
    void createTask_ShouldThrowException_WhenDescriptionTooLong() {
        //Arrange
        String longDescription = VALID_DESCRIPTION.repeat(1001);
        TaskRequestDto invalidRequest = TaskRequestDto.builder()
            .title(VALID_TITLE)
            .description(longDescription)
            .build();

        // Act & Assert
        assertThatThrownBy(() -> taskService.createTask(invalidRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("не должно превышать 1000 символов");
    }

    @Test
    void createTask_ShouldThrowException_WhenTitleAlreadyExists(){
        // Arrange
        when(taskRepository.existsByTitle(validRequest.title())).thenReturn(true);
        // Act & Assert
        assertThatThrownBy(() -> taskService.createTask(validRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("уже существует");
    }

}

