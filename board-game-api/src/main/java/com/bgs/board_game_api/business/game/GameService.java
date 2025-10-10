package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.domain.gameDTO.*;

public interface GameService {
    GameData getGame(long gameId);
    GetAllGamesResponse getGames(GetAllGamesRequest request);
    CreateGameResponse createGame(CreateGameRequest request);
    void updateGame(UpdateGameRequest request);
    void deleteGame(long gameId);
}
