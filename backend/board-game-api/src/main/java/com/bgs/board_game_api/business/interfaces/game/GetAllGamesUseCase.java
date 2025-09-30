package com.bgs.board_game_api.business.interfaces.game;

import com.bgs.board_game_api.domain.game.GetAllGamesRequest;
import com.bgs.board_game_api.domain.game.GetAllGamesResponse;

public interface GetAllGamesUseCase {
    GetAllGamesResponse getGames(GetAllGamesRequest request);
}


