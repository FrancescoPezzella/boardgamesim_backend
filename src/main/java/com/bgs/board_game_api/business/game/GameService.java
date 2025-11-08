package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.dto.game.*;

public interface GameService {

    GameDto getGame(long gameId);
    GetAllGamesResponse getGames();
    CreateGameResponse createGame(CreateGameRequest request);
    void updateGame(long gameId, CreateGameRequest request);
    void deleteGame(long gameId);

}
