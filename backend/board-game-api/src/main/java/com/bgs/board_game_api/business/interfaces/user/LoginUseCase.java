package com.bgs.board_game_api.business.interfaces.user;

import com.bgs.board_game_api.domain.user.LogInRequest;
import com.bgs.board_game_api.domain.user.LogInResponse;

public interface LoginUseCase {
    LogInResponse loginUser(LogInRequest request);
}
