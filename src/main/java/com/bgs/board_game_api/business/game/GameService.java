package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.dto.game.*;

public interface GameService {

    GameDto getGame(long gameId);
    GetAllGamesResponse getGames(GetAllGamesRequest request);
    CreateGameResponse createGame(GameRequest request);
    void updateGame(long gameId, GameRequest request);
    void deleteGame(long gameId);

}
