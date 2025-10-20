package com.bgs.board_game_api.common.exception;

import lombok.Getter;

@Getter
public class GameNotFoundException extends RuntimeException {
    private final Long gameId;

    public GameNotFoundException(Long gameId) {
        super("Game with ID " + gameId + " not found");
        this.gameId = gameId;
    }

}
