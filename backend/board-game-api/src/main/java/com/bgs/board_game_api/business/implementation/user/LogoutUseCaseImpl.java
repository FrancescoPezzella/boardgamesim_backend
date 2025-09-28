package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.business.LogoutUseCase;
import com.bgs.board_game_api.domain.user.LogOutRequest;
import com.bgs.board_game_api.domain.user.LogOutResponse;
import com.bgs.board_game_api.security.JwtTokenProvider;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LogoutUseCaseImpl implements LogoutUseCase {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public LogOutResponse logoutUser(LogOutRequest request) {
        try {
            // Validate the token
            if (jwtTokenProvider.validateToken(request.getAccessToken())) {
                // Token is valid, logout successful
                return LogOutResponse.builder()
                        .message("User logged out successfully")
                        .success(true)
                        .build();
            } else {
                // Token is invalid
                return LogOutResponse.builder()
                        .message("Invalid token")
                        .success(false)
                        .build();
            }
        } catch (Exception e) {
            // Handle any errors during logout
            return LogOutResponse.builder()
                    .message("Logout failed: " + e.getMessage())
                    .success(false)
                    .build();
        }
    }
}
