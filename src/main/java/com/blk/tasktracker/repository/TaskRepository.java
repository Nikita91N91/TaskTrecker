package com.blk.tasktracker.repository;

import com.blk.tasktracker.model.Task;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, UUID> {

    boolean existsByTitle(String title);

    boolean existsByTitleAndIdNot(String title, UUID id);
}
