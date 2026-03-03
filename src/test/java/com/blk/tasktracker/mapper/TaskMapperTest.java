package com.blk.tasktracker.mapper;

import com.blk.tasktracker.dto.request.TaskRequestDto;
import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.model.Task;
import com.blk.tasktracker.model.enums.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TaskMapperTest {

    private final TaskMapper mapper = Mappers.getMapper(TaskMapper.class);

    private String taskId;
    private LocalDateTime now;
    private Task task;
    private TaskRequestDto requestDto;

    @BeforeEach
    void setUp() {
        taskId = "507f1f77bcf86cd799439011";
        now = LocalDateTime.now();

        // Создаем Task для теста toTaskResponseDto
        task = new Task();
        task.setId(taskId);
        task.setTitle("Test Title");
        task.setDescription("Test Description");
        task.setTaskStatus(TaskStatus.IN_PROGRESS);  // Не TODO, чтобы проверить сохранение
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        // Создаем RequestDto для теста toTask
        requestDto = TaskRequestDto.builder()
            .title("New Task")
            .description("New Description")
            .build();
    }

    @Test
    void toTaskResponseDto_ShouldMapAllFields() {
        // Act
        TaskResponseDto responseDto = mapper.toTaskResponseDto(task);

        // Assert - проверяем ВСЕ поля
        assertThat(responseDto).isNotNull();
        assertThat(responseDto.id()).isEqualTo(taskId);
        assertThat(responseDto.title()).isEqualTo("Test Title");
        assertThat(responseDto.description()).isEqualTo("Test Description");
        assertThat(responseDto.taskStatus()).isEqualTo(
            TaskStatus.IN_PROGRESS);  // Статус сохранился!
        assertThat(responseDto.createdAt()).isEqualTo(now);
        assertThat(responseDto.updatedAt()).isEqualTo(now);
    }

    @Test
    void toTask_ShouldMapAllFields() {
        // Act
        Task result = mapper.toTask(requestDto);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull();  // ID должен быть null (Hibernate сгенерирует)
        assertThat(result.getTitle()).isEqualTo("New Task");
        assertThat(result.getDescription()).isEqualTo("New Description");
        assertThat(result.getTaskStatus()).isEqualTo(TaskStatus.TODO);  // Должен быть
        assertThat(result.getCreatedAt()).isNotEqualTo(LocalDateTime.now());  // Hibernate заполнит
        assertThat(result.getUpdatedAt()).isNotEqualTo(LocalDateTime.now());  // Hibernate заполнит
    }

    @Test
    void toTaskResponseDto_ShouldHandleNullFields() {
        // Arrange
        task.setDescription(null);
        task.setCreatedAt(null);
        task.setUpdatedAt(null);

        // Act
        TaskResponseDto responseDto = mapper.toTaskResponseDto(task);

        // Assert
        assertThat(responseDto).isNotNull();
        assertThat(responseDto.id()).isEqualTo(taskId);
        assertThat(responseDto.title()).isEqualTo("Test Title");
        assertThat(responseDto.description()).isNull();  // Должен быть null
        assertThat(responseDto.taskStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(responseDto.createdAt()).isNull();  // Должен быть null
        assertThat(responseDto.updatedAt()).isNull();  // Должен быть null
    }

    @Test
    void toTask_ShouldHandleNullDescription() {
        // Arrange
        TaskRequestDto requestWithNullDesc = TaskRequestDto.builder()
            .title("Task Title")
            .description(null)
            .build();

        // Act
        Task result = mapper.toTask(requestWithNullDesc);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Task Title");
        assertThat(result.getDescription()).isNull();  // Должен быть null
        assertThat(result.getTaskStatus()).isEqualTo(TaskStatus.TODO);  // Статус всё равно TODO
    }

    @Test
    void toTask_ShouldHandleEmptyDescription() {
        // Arrange
        TaskRequestDto requestWithEmptyDesc = TaskRequestDto.builder()
            .title("Task Title")
            .description("")
            .build();

        // Act
        Task result = mapper.toTask(requestWithEmptyDesc);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Task Title");
        assertThat(result.getDescription()).isEmpty();  // Должна быть пустая строка
        assertThat(result.getTaskStatus()).isEqualTo(TaskStatus.TODO);
    }

    @Test
    void toTask_ShouldAlwaysSetDefaultStatus() {
        // Arrange - пробуем создать задачу
        TaskRequestDto request = TaskRequestDto.builder()
            .title("Any Task")
            .description("Any Description")
            .build();

        // Act
        Task result = mapper.toTask(request);

        // Assert - статус всегда TODO
        assertThat(result.getTaskStatus()).isEqualTo(TaskStatus.TODO);
    }

    @Test
    void toTaskResponseDto_ShouldPreserveOriginalStatus() {
        // Arrange - проверяем все статусы
        TaskStatus[] allStatuses = TaskStatus.values();

        for (TaskStatus status : allStatuses) {
            task.setTaskStatus(status);

            // Act
            TaskResponseDto responseDto = mapper.toTaskResponseDto(task);

            // Assert - статус должен сохраниться
            assertThat(responseDto.taskStatus())
                .as("Статус %s должен сохраниться", status)  // сообщение при ошибке
                .isEqualTo(status);
        }
    }
}