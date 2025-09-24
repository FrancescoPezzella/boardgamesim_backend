package com.bgs.board_game_api.business;

import com.bgs.board_game_api.domain.GetAllGamesRequest;
import com.bgs.board_game_api.domain.GetAllGamesResponse;

public interface GetAllGamesUseCase {
    GetAllGamesResponse getGames(GetAllGamesRequest request);
}


