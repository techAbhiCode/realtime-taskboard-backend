package com.example.realtime_taskboard.repository;

import com.example.realtime_taskboard.model.Task;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TaskRepository extends MongoRepository<Task, String> {

    // Custom query to find all tasks that belong to a specific board
    List<Task> findByBoardId(String boardId);
}
