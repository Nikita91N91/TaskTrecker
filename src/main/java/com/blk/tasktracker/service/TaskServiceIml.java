package com.blk.tasktracker.service;

import com.blk.tasktracker.dto.request.TaskRequestDto;
import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.exception.BadRequestException;
import com.blk.tasktracker.exception.TaskNotFoundException;
import com.blk.tasktracker.mapper.TaskMapper;
import com.blk.tasktracker.model.Task;
import com.blk.tasktracker.model.enums.TaskStatus;
import com.blk.tasktracker.repository.TaskRepository;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class TaskServiceIml implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Override
    public TaskResponseDto createTask(TaskRequestDto taskRequestDto) {

        log.info("Создание новой задачи: {}", taskRequestDto.title());

        // Бизнес-валидация
        validateTaskRequest(taskRequestDto);

        // Проверка на дубликаты (пример бизнес-логики)
        if (taskRepository.existsByTitle(taskRequestDto.title())) {
            throw new BadRequestException(
                String.format("Задача с названием '%s' уже существует",
                    taskRequestDto.title())
            );
        }

        // Шаг 1: Конвертируем DTO в Entity
        Task task = taskMapper.toTask(taskRequestDto);

        // Шаг 2: Сохраняем в базу данных
        Task savedTask = taskRepository.save(task);

        // Вручную устанавливаем даты (вместо @CreationTimestamp)
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        log.info("Задача создана с ID: {}", savedTask.getId());

        // Шаг 3: Конвертируем Entity обратно в Response DTO
        return taskMapper.toTaskResponseDto(savedTask);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDto> getAllTasks() {

        log.info("Получение списка задач");
        List<Task> tasks = taskRepository.findAll();

        if (tasks.isEmpty()) {
            log.info("Список задач пуст");
            return Collections.emptyList();
        }

        return tasks.stream()
            .map(taskMapper::toTaskResponseDto)
            .collect(Collectors.toList());
    }

    @Override
    public TaskResponseDto getTaskById(String id) {
        log.info("Поиск задачи по ID: {}", id);

        Task task = taskRepository.findById(id)
            .orElseThrow(
                () -> new TaskNotFoundException(
                    String.format("Задача с ID %s не найдена", id)
                ));
        return taskMapper.toTaskResponseDto(task);
    }

    @Override
    public TaskResponseDto updateTask(String id, TaskRequestDto taskRequestDto) {
        log.info("Обновление задачи с ID: {}", id);

        if (taskRequestDto.title() == null && taskRequestDto.description() == null) {
            throw new BadRequestException("Нет данных для обновления");
        }
        // Проверяем существование задачи
        Task existingTask = taskRepository.findById(id)
            .orElseThrow(() -> new TaskNotFoundException(
                String.format("Задача с ID %s не найдена", id)
            ));

        validateTaskRequest(taskRequestDto);

        // Проверка на дубликат названия (исключая текущую задачу)
        if (taskRepository.existsByTitleAndIdNot(taskRequestDto.title(), id)) {
            throw new BadRequestException(
                String.format("Задача с названием '%s' уже существует",
                    taskRequestDto.title())
            );
        }

        // Обновляем поля
        existingTask.setTitle(taskRequestDto.title());
        existingTask.setDescription(taskRequestDto.description());

        Task updatedTask = taskRepository.save(existingTask);
        log.info("Задача с ID {} обновлена", id);

        return taskMapper.toTaskResponseDto(updatedTask);
    }

    @Override
    public void deleteTask(String id) {
        log.info("Удаление задачи с ID: {}", id);

        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(
                String.format("Задача с ID %s не найдена", id)
            );
        }

        taskRepository.deleteById(id);
        log.info("Задача с ID {} удалена", id);
    }

    @Override
    public TaskResponseDto updateTaskStatus(String id, TaskStatus newStatus) {

        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new TaskNotFoundException("Задача не найдена: " + id));

        // Бизнес-логика для статусов
        if (task.getTaskStatus() == TaskStatus.DONE && newStatus != TaskStatus.DONE) {
            throw new BadRequestException("Нельзя изменить выполненную задачу");
        }

        if (newStatus == TaskStatus.DONE && task.getTaskStatus() != TaskStatus.IN_PROGRESS) {
            throw new BadRequestException("Задачу нужно сначала взять в работу");
        }

        // Изменяем статус
        task.setTaskStatus(newStatus);

        // Сохраняем изменения в БД
        Task updatedTask = taskRepository.save(task);

        log.info("Статус задачи {} успешно изменен на {}", id, newStatus);

        return taskMapper.toTaskResponseDto(updatedTask);

    }


    private void validateTaskRequest(TaskRequestDto request) {
        if (request.title().length() < 3) {
            throw new BadRequestException("Название задачи должно содержать минимум 3 символа");
        }

        if (request.title().length() > 100) {
            throw new BadRequestException("Название задачи не должно превышать 100 символов");
        }

        if (request.description() != null && request.description().length() > 1000) {
            throw new BadRequestException("Описание задачи не должно превышать 1000 символов");
        }
    }
}