package com.example.realtime_taskboard.service;

import com.example.realtime_taskboard.model.Board;
import com.example.realtime_taskboard.model.Task;
import com.example.realtime_taskboard.model.User;
import com.example.realtime_taskboard.repository.BoardRepository;
import com.example.realtime_taskboard.repository.TaskRepository;
import com.example.realtime_taskboard.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public Task createTask(String boardId, Task task) {
        // Get current user and verify they are a member of the board
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        Board board = boardRepository.findById(boardId).orElseThrow(() -> new RuntimeException("Board not found"));

        if (!board.getMemberIds().contains(user.getId())) {
            throw new IllegalStateException("User is not a member of this board");
        }

        task.setBoardId(boardId);
        task.setStatus("TO_DO"); // Default status
        Task savedTask = taskRepository.save(task);

        // Notify all subscribers on the board-specific topic
        messagingTemplate.convertAndSend("/topic/board/" + boardId, savedTask);

        return savedTask;
    }

    public List<Task> getTasksByBoardId(String boardId) {
        // Get current user and verify they are a member of the board
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        Board board = boardRepository.findById(boardId).orElseThrow(() -> new RuntimeException("Board not found"));

        if (!board.getMemberIds().contains(user.getId())) {
            throw new IllegalStateException("User is not a member of this board");
        }

        return taskRepository.findByBoardId(boardId);
    }
    public Task updateTaskStatus(String taskId, String newStatus) {
        // Step 1: Find the task
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));

        // Step 2: Verify the user has permission for this task's board
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        Board board = boardRepository.findById(task.getBoardId()).orElseThrow(() -> new RuntimeException("Board not found"));

        if (!board.getMemberIds().contains(user.getId())) {
            throw new IllegalStateException("User does not have permission to modify this task");
        }

        // Step 3: Update the status and save
        task.setStatus(newStatus);
        Task updatedTask = taskRepository.save(task);

        // Step 4: Broadcast the update to all board members
        messagingTemplate.convertAndSend("/topic/board/" + updatedTask.getBoardId(), updatedTask);

        return updatedTask;
    }
    // ... inside the TaskService class ...

    public Task assignTask(String taskId, String userIdToAssign) {
        // Step 1: Find all necessary entities
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        Board board = boardRepository.findById(task.getBoardId())
                .orElseThrow(() -> new RuntimeException("Board not found"));
        User userToAssign = userRepository.findById(userIdToAssign)
                .orElseThrow(() -> new RuntimeException("User to assign not found"));

        // Step 2: Get the current user who is performing the action
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        // Step 3: Authorization Checks
        // Check if the current user is a member of the board
        if (!board.getMemberIds().contains(currentUser.getId())) {
            throw new IllegalStateException("You are not a member of this board.");
        }
        // Check if the user to be assigned is also a member of the board
        if (!board.getMemberIds().contains(userToAssign.getId())) {
            throw new IllegalStateException("Cannot assign a task to a user who is not a member of the board.");
        }

        // Step 4: Update the task and save
        task.setAssignedToId(userToAssign.getId());
        Task updatedTask = taskRepository.save(task);

        // Step 5: Send TWO WebSocket messages
        // Message 1: To the whole board, so everyone sees the updated task
        messagingTemplate.convertAndSend("/topic/board/" + board.getId(), updatedTask);
        // Message 2: A personal notification to the newly assigned user
        messagingTemplate.convertAndSend("/topic/user/" + userToAssign.getId(), "You have been assigned a new task: " + updatedTask.getTitle());

        return updatedTask;
    }
}