package com.blk.tasktracker.service;


import com.blk.tasktracker.dto.request.TaskRequestDto;
import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.model.enums.TaskStatus;
import java.util.List;
import java.util.UUID;

public interface TaskService {

    TaskResponseDto createTask(TaskRequestDto taskRequestDto);

    List<TaskResponseDto> getAllTasks();

    TaskResponseDto getTaskById(UUID id);

    TaskResponseDto updateTask(UUID id, TaskRequestDto taskRequestDto);

    void deleteTask(UUID id);

    TaskResponseDto updateTaskStatus(UUID id, TaskStatus newStatus);
}
