package com.example.realtime_taskboard.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "tasks")
public class Task {

    @Id
    private String id;

    private String title;
    private String description;
    private String status; // e.g., "TO_DO", "IN_PROGRESS", "DONE"
    private String boardId; // Links the task to a specific board
    private String assignedToId; // Optional: ID of the user the task is assigned to
}