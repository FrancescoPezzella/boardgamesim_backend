package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.RegisterUseCase;
import com.bgs.board_game_api.domain.RegisterRequest;
import com.bgs.board_game_api.domain.RegisterResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {
    private final RegisterUseCase registerUseCase;
//    private final LoginUseCase loginUseCase;
//    private final RefreshTokenUseCase refreshTokenUseCase;
//    private final LogoutUseCase logoutUseCase;

    // needs to be tested
    @PostMapping()
    public ResponseEntity<RegisterResponse> register(@RequestBody @Valid RegisterRequest request) {
        RegisterResponse response = registerUseCase.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // random comment



}
