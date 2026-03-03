package com.blk.tasktracker.model;

import com.blk.tasktracker.model.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data  // Включает @Getter, @Setter, @ToString и т.д.
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tasks")  // вместо @Entity и @Table
public class Task {

    @Id  // вместо @Id и @GeneratedValue
    private String id;  // MongoDB использует String для ID

    private String title;

    private String description;

    private TaskStatus taskStatus;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();
}