package com.bgs.board_game_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/hello")
    public String hello() {
        return "Hello - Board Game API test!";
    }

    @GetMapping("/api/pipeline_test")
    public String pipeline_test() {
        return "Hello - this is a pipeline test!";
    }
}
