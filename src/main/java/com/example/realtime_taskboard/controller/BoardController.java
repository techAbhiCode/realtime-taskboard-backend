package com.example.realtime_taskboard.controller;

import com.example.realtime_taskboard.dto.InviteRequest;
import com.example.realtime_taskboard.model.Board;
import com.example.realtime_taskboard.model.User;
import com.example.realtime_taskboard.service.BoardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boards")
public class BoardController {

    @Autowired
    private BoardService boardService;

    @PostMapping
    public ResponseEntity<Board> createBoard(@RequestBody Board board) {
        Board createdBoard = boardService.createBoard(board);
        return ResponseEntity.ok(createdBoard);
    }
    @GetMapping
    public ResponseEntity<List<Board>> getBoardsForUser() {
        List<Board> boards = boardService.getBoardsForCurrentUser();
        return ResponseEntity.ok(boards);
    }
    @PostMapping("/{boardId}/members")
    public ResponseEntity<Board> addMember(@PathVariable String boardId, @RequestBody InviteRequest request) {
        Board updatedBoard = boardService.addMemberToBoard(boardId, request.getUsername());
        return ResponseEntity.ok(updatedBoard);
    }
    @GetMapping("/{boardId}/members")
    public ResponseEntity<List<User>> getBoardMembers(@PathVariable String boardId) {
        // We will add a permission check here in the service later for security
        return ResponseEntity.ok(boardService.getBoardMembers(boardId));
    }
}
