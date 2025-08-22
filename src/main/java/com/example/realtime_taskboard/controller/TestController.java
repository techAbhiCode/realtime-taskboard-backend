package com.example.realtime_taskboard.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/secure-data")
    public String getSecureData() {
        // This endpoint can only be accessed by authenticated users
        return "This is secure data for logged-in users!";
    }
}
