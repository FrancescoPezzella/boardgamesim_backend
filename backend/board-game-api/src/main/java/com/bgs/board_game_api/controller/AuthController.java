package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.LoginUseCase;
import com.bgs.board_game_api.business.RegisterUseCase;
import com.bgs.board_game_api.domain.user.LogInRequest;
import com.bgs.board_game_api.domain.user.LogInResponse;
import com.bgs.board_game_api.domain.user.RegisterRequest;
import com.bgs.board_game_api.domain.user.RegisterResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {
    private final RegisterUseCase registerUseCase;
    private final LoginUseCase loginUseCase;
    // private final RefreshTokenUseCase refreshTokenUseCase;
    // private final LogoutUseCase logoutUseCase;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody @Valid RegisterRequest request) {
        RegisterResponse response = registerUseCase.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LogInResponse> login(@RequestBody @Valid LogInRequest request) {
        LogInResponse response = loginUseCase.loginUser(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> checkAuthStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("authenticated", true);
        status.put("timestamp", LocalDateTime.now());
        status.put("message", "You are logged in and authenticated");
        return ResponseEntity.ok(status);
    }

    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateToken() {
        Map<String, Object> validation = new HashMap<>();
        validation.put("valid", true);
        validation.put("timestamp", LocalDateTime.now());
        validation.put("message", "Token is valid and not expired");
        return ResponseEntity.ok(validation);
    }

    // Pipeline test
}
