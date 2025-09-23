package com.bgs.board_game_api.exception;

public class GameNotFoundException extends RuntimeException {
    private final Long gameId;

    public GameNotFoundException(Long gameId) {
        super("Game with ID " + gameId + " not found");
        this.gameId = gameId;
    }

    public Long getGameId() {
        return gameId;
    }
}
