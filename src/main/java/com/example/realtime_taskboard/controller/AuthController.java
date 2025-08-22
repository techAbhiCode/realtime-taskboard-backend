package com.example.realtime_taskboard.controller;

import com.example.realtime_taskboard.dto.LoginRequest;
import com.example.realtime_taskboard.dto.LoginResponse;
import com.example.realtime_taskboard.model.User;
import com.example.realtime_taskboard.repository.UserRepository;
import com.example.realtime_taskboard.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @Autowired // Add this
    private UserRepository userRepository;

    @PostMapping("/register")
    public User registerUser(@RequestBody User user){
        return authService.registerUser(user);
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@RequestBody LoginRequest loginRequest) {
        String token = authService.loginUser(loginRequest);
        return ResponseEntity.ok(new LoginResponse(token));
    }
    @GetMapping("/me") // Add this new method
    public ResponseEntity<User> getCurrentUser(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(user);
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello, authenticated user!";
    }
}
