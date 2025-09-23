package com.bgs.board_game_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/hello")
    public String hello() {
        return "Hello from Board Game API!";
    }

    @GetMapping("/api/status")
    public String status() {
        return "Backend is running successfully!";
    }
}
