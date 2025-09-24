package com.bgs.board_game_api.business;

import com.bgs.board_game_api.domain.CreateGameRequest;
import com.bgs.board_game_api.domain.CreateGameResponse;

public interface CreateGameUseCase {
    CreateGameResponse createGame(CreateGameRequest request);
}


