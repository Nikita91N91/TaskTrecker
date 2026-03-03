package com.blk.tasktracker.service;


import com.blk.tasktracker.dto.request.TaskRequestDto;
import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.model.enums.TaskStatus;
import java.util.List;


public interface TaskService {

    TaskResponseDto createTask(TaskRequestDto taskRequestDto);

    List<TaskResponseDto> getAllTasks();

    TaskResponseDto getTaskById(String id);

    TaskResponseDto updateTask(String id, TaskRequestDto taskRequestDto);

    void deleteTask(String id);

    TaskResponseDto updateTaskStatus(String id, TaskStatus newStatus);
}
