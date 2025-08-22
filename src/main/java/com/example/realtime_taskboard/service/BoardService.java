package com.example.realtime_taskboard.service;

import com.example.realtime_taskboard.model.Board;
import com.example.realtime_taskboard.model.User;
import com.example.realtime_taskboard.repository.BoardRepository;
import com.example.realtime_taskboard.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BoardService {

    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public Board createBoard(Board board) {
        // Step 1: Get the currently logged-in user's username
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        // Step 2: Find the user in the database
        User owner = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Step 3: Set the owner and initial members
        board.setOwnerId(owner.getId());
        Set<String> members = new HashSet<>();
        members.add(owner.getId()); // The owner is always the first member
        board.setMemberIds(members);

        Board savedBoard = boardRepository.save(board);
        String ownerId = savedBoard.getOwnerId();
        System.out.println("DEBUG: Sending message to WebSocket topic: /topic/boards/" + ownerId);
        messagingTemplate.convertAndSend("/topic/boards/" + ownerId, savedBoard);

        return savedBoard;
//         Step 4: Save the new board to the database
//        return boardRepository.save(board);
    }
    public List<Board> getBoardsForCurrentUser() {
        // Step 1: Get the currently logged-in user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));
        String userId = currentUser.getId();

        // Step 2: Use the repository to find all relevant boards
        return boardRepository.findByOwnerIdOrMemberIdsContaining(userId, userId);
    }
    public Board addMemberToBoard(String boardId, String usernameToInvite) {
        // Step 1: Find the board and the user to invite
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new RuntimeException("Board not found"));
        User userToInvite = userRepository.findByUsername(usernameToInvite)
                .orElseThrow(() -> new RuntimeException("User to invite not found"));

        // Step 2: Get the current user (the inviter)
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        // Step 3: Authorization Check - Only the owner can invite
        if (!board.getOwnerId().equals(currentUser.getId())) {
            throw new IllegalStateException("Only the board owner can invite members");
        }

        // Step 4: Add the new member and save the board
        board.getMemberIds().add(userToInvite.getId());
        Board updatedBoard = boardRepository.save(board);

        // Step 5: (Optional) Notify the invited user in real-time
        messagingTemplate.convertAndSend("/topic/user/" + userToInvite.getId(), "You've been added to the board: " + board.getName());

        return updatedBoard;
    }
    public List<User> getBoardMembers(String boardId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new RuntimeException("Board not found"));

        // Use the repository to find all users whose IDs are in the memberIds set
        return (List<User>) userRepository.findAllById(board.getMemberIds());
    }
}
