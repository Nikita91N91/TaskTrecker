package com.blk.tasktracker.mapper;

import com.blk.tasktracker.dto.request.TaskRequestDto;
import com.blk.tasktracker.dto.response.TaskResponseDto;
import com.blk.tasktracker.model.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaskMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "taskStatus", source = "taskStatus")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    TaskResponseDto toTaskResponseDto(Task task);

    @Mapping(target = "taskStatus", constant = "TODO")
    @Mapping(target = "id", ignore = true)  // MongoDB сгенерирует сама
    @Mapping(target = "createdAt", ignore = true)  // Заполним в сервисе
    @Mapping(target = "updatedAt", ignore = true)  // Заполним в сервисе
    Task toTask(TaskRequestDto taskRequestDto);
}