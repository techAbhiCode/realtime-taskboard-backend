package com.example.realtime_taskboard.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Set;

@Data
@Document(collection = "boards")
public class Board {

    @Id
    private String id;

    private String name;

    private String ownerId; // ID of the user who created the board

    private Set<String> memberIds; // A set of user IDs who are members
}
