package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.business.LoginUseCase;
import com.bgs.board_game_api.domain.user.LogInRequest;
import com.bgs.board_game_api.domain.user.LogInResponse;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import com.bgs.board_game_api.security.JwtTokenProvider;
import lombok.AllArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LoginUseCaseImpl implements LoginUseCase {

        private final AuthenticationManager authenticationManager;
        private final JwtTokenProvider jwtTokenProvider;
        private final UserRepository userRepository;

        @Override
        public LogInResponse loginUser(LogInRequest request) {
                try {
                        System.out.println("Attempting login for email: " + request.getEmail());

                        // Check if user exists first
                        UserEntity user = userRepository.findByEmail(request.getEmail())
                                        .orElseThrow(() -> new RuntimeException(
                                                        "User not found with email: " + request.getEmail()));

                        System.out.println("User found: " + user.getUsername());
                        System.out.println("Stored password hash: " + user.getPassword());

                        // Authenticate user credentials
                        Authentication authentication = authenticationManager.authenticate(
                                        new UsernamePasswordAuthenticationToken(
                                                        request.getEmail(),
                                                        request.getPassword()));

                        System.out.println("Authentication successful");

                        // Generate tokens
                        String accessToken = jwtTokenProvider.generateAccessToken(user);
                        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

                        return LogInResponse.builder()
                                        .accessToken(accessToken)
                                        .refreshToken(refreshToken)
                                        .tokenType("Bearer")
                                        .expiresIn(jwtTokenProvider.getAccessTokenExpirationTime())
                                        .user(LogInResponse.UserInfo.builder()
                                                        .id(user.getId())
                                                        .email(user.getEmail())
                                                        .username(user.getUsername())
                                                        .build())
                                        .build();

                } catch (AuthenticationException e) {
                        System.out.println("Authentication failed: " + e.getMessage());
                        e.printStackTrace();
                        throw new RuntimeException("Invalid credentials: " + e.getMessage());
                } catch (Exception e) {
                        System.out.println("Unexpected error during login: " + e.getMessage());
                        e.printStackTrace();
                        throw new RuntimeException("Login failed: " + e.getMessage());
                }
        }
}
