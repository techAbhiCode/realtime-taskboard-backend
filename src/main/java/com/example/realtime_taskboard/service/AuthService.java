package com.example.realtime_taskboard.service;

import com.example.realtime_taskboard.dto.LoginRequest;
import com.example.realtime_taskboard.model.User;
import com.example.realtime_taskboard.repository.UserRepository;
import com.example.realtime_taskboard.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    public User registerUser(User user){
        //check if user already exist
        if (userRepository.findByUsername(user.getUsername()).isPresent()){
            throw new RuntimeException("Username is already in use");
        }
        //Encode users password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }
    public String loginUser(LoginRequest loginRequest) {
        // This line will authenticate the user. If credentials are bad, it throws an exception.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        // If authentication is successful, generate a token
        return jwtUtil.generateToken(loginRequest.getUsername());
    }
}
