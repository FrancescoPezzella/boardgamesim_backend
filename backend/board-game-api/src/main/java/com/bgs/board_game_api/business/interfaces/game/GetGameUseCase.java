package com.bgs.board_game_api.business.interfaces.game;

import com.bgs.board_game_api.domain.game.GameData;

public interface GetGameUseCase {
    GameData getGame(long gameId);
}
