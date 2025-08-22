package com.example.realtime_taskboard.repository;

import com.example.realtime_taskboard.model.Board;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BoardRepository extends MongoRepository<Board, String> {

    // Custom query to find all boards where a user is either the owner OR a member
    List<Board> findByOwnerIdOrMemberIdsContaining(String ownerId, String memberId);
}