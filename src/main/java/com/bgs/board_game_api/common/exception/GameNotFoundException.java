package com.bgs.board_game_api.common.exception;

import lombok.Getter;

@Getter
public class GameNotFoundException extends RuntimeException {
    private static final String MESSAGE_TEMPLATE = "Game with ID %d not found";
    private final Long gameId;

    public GameNotFoundException(Long gameId) {
        super(String.format(MESSAGE_TEMPLATE, gameId));
        this.gameId = gameId;
    }
}
