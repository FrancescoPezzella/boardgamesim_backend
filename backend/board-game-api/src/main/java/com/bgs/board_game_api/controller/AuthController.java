package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.interfaces.user.LoginUseCase;
import com.bgs.board_game_api.business.interfaces.user.LogoutUseCase;
import com.bgs.board_game_api.business.interfaces.user.RegisterUseCase;
import com.bgs.board_game_api.domain.user.LogInRequest;
import com.bgs.board_game_api.domain.user.LogInResponse;
import com.bgs.board_game_api.domain.user.LogOutRequest;
import com.bgs.board_game_api.domain.user.RegisterRequest;
import com.bgs.board_game_api.domain.user.RegisterResponse;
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
    private final RegisterUseCase registerUseCase;
    private final LoginUseCase loginUseCase;
    private final LogoutUseCase logoutUseCase;

    // Testing for pipeline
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

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody @Valid LogOutRequest request) {
        logoutUseCase.logoutUser(request);
        return ResponseEntity.noContent().build();
    }
}
