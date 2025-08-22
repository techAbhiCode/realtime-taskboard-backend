package com.example.realtime_taskboard.controller;

import com.example.realtime_taskboard.dto.AssignTaskRequest;
import com.example.realtime_taskboard.dto.UpdateTaskStatusRequest;
import com.example.realtime_taskboard.model.Task;
import com.example.realtime_taskboard.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PostMapping("/boards/{boardId}/tasks")
    public ResponseEntity<Task> createTask(@PathVariable String boardId, @RequestBody Task task) {
        return ResponseEntity.ok(taskService.createTask(boardId, task));
    }

    @GetMapping("/boards/{boardId}/tasks")
    public ResponseEntity<List<Task>> getTasksForBoard(@PathVariable String boardId) {
        return ResponseEntity.ok(taskService.getTasksByBoardId(boardId));
    }
    @PatchMapping("/tasks/{taskId}")
    public ResponseEntity<Task> updateTaskStatus(
            @PathVariable String taskId,
            @RequestBody UpdateTaskStatusRequest request) {
        return ResponseEntity.ok(taskService.updateTaskStatus(taskId, request.getStatus()));
    }
    @PatchMapping("/{taskId}/assign")
    public ResponseEntity<Task> assignTask(
            @PathVariable String taskId,
            @RequestBody AssignTaskRequest request) {
        return ResponseEntity.ok(taskService.assignTask(taskId, request.getUserId()));
    }
}