package com.bgs.board_game_api.business;

import com.bgs.board_game_api.domain.RegisterRequest;
import com.bgs.board_game_api.domain.RegisterResponse;

public interface RegisterUseCase {
    RegisterResponse registerUser(RegisterRequest request);
}
