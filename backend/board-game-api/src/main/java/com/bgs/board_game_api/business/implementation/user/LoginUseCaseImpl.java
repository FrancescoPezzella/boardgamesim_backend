package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.business.LoginUseCase;
import com.bgs.board_game_api.domain.user.LogInRequest;
import com.bgs.board_game_api.domain.user.LogInResponse;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import com.bgs.board_game_api.security.JwtTokenProvider;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class LoginUseCaseImpl implements LoginUseCase {

        private final AuthenticationManager authenticationManager;
        private final JwtTokenProvider jwtTokenProvider;
        private final UserRepository userRepository;

        @Override
        public LogInResponse loginUser(LogInRequest request) {
                try {
                        log.debug("Attempting login for email: {}", request.getEmail());

                        // Authenticate user credentials
                        Authentication authentication = authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                        request.getEmail(),
                                        request.getPassword()));

                        // Check if user exists
                        UserEntity user = userRepository.findByEmail(request.getEmail())
                                        .orElseThrow(() -> new RuntimeException("Invalid credentials"));

                        log.debug("User found: {}", user.getUsername());

                        log.debug("User {} authenticated successfully", user.getUsername());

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
                        log.warn("Authentication failed for email: {}", request.getEmail());
                        throw new RuntimeException("Invalid credentials");
                } catch (Exception e) {
                        log.error("Unexpected error during login", e);
                        throw new RuntimeException("Login failed");
                }
        }
}
