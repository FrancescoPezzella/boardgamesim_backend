package com.bgs.board_game_api.business;

import com.bgs.board_game_api.domain.user.LogOutRequest;

public interface LogoutUseCase {
    void logoutUser(LogOutRequest request);
}
