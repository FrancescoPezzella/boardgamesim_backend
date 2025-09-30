package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.business.interfaces.user.LogoutUseCase;
import com.bgs.board_game_api.domain.user.LogOutRequest;
import com.bgs.board_game_api.security.JwtTokenProvider;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LogoutUseCaseImpl implements LogoutUseCase {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public void logoutUser(LogOutRequest request) {
        // Validate the token - if invalid, let the security filter handle it
        if (!jwtTokenProvider.validateToken(request.getAccessToken())) {
            throw new IllegalArgumentException("Invalid token");
        }
        // Logout is successful if no exception is thrown
    }
}
