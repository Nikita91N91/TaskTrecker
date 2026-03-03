package com.blk.tasktracker.repository;

import com.blk.tasktracker.model.Task;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends MongoRepository<Task, String> {

    boolean existsByTitle(String title);

    boolean existsByTitleAndIdNot(String title, String id);
}
