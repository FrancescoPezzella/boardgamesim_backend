package com.bgs.board_game_api.business.interfaces.game;

import com.bgs.board_game_api.domain.game.CreateGameRequest;
import com.bgs.board_game_api.domain.game.CreateGameResponse;

public interface CreateGameUseCase {
    CreateGameResponse createGame(CreateGameRequest request);
}


