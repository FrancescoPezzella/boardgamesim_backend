package com.bgs.board_game_api.business;

import com.bgs.board_game_api.domain.user.LogOutRequest;
import com.bgs.board_game_api.domain.user.LogOutResponse;

public interface LogoutUseCase {
    LogOutResponse logoutUser(LogOutRequest request);
}
