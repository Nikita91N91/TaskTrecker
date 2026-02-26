package com.blk.tasktracker.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TaskStatus {
    TODO,       // К выполнению
    IN_PROGRESS, // В процессе
    DONE,        // Выполнено
    CANCELLED    // Отменено
}
