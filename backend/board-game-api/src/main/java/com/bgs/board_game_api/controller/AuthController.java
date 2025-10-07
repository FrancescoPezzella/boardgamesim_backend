package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.user.UserService;
import com.bgs.board_game_api.domain.userDTO.LogInRequest;
import com.bgs.board_game_api.domain.userDTO.LogInResponse;
import com.bgs.board_game_api.domain.userDTO.LogOutRequest;
import com.bgs.board_game_api.domain.userDTO.RegisterRequest;
import com.bgs.board_game_api.domain.userDTO.RegisterResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody @Valid RegisterRequest request) {
        RegisterResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LogInResponse> login(@RequestBody @Valid LogInRequest request) {
        LogInResponse response = userService.loginUser(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody @Valid LogOutRequest request) {
        userService.logoutUser(request);
        return ResponseEntity.noContent().build();
    }
}
