package com.bgs.board_game_api.business;

import com.bgs.board_game_api.domain.game.UpdateGameRequest;

public interface UpdateGameUseCase {
    void updateGame(UpdateGameRequest request);
}