package com.bgs.board_game_api.business.interfaces.user;

import com.bgs.board_game_api.domain.user.LogOutRequest;

public interface LogoutUseCase {
    void logoutUser(LogOutRequest request);
}
