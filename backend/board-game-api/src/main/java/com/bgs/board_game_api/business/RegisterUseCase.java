package com.bgs.board_game_api.business;

import com.bgs.board_game_api.domain.user.RegisterRequest;
import com.bgs.board_game_api.domain.user.RegisterResponse;

public interface RegisterUseCase {
    RegisterResponse registerUser(RegisterRequest request);
}
