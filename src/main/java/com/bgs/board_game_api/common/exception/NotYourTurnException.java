package com.bgs.board_game_api.common.exception;

import lombok.Getter;

@Getter
public class NotYourTurnException extends RuntimeException {
    private static final String MESSAGE_TEMPLATE = "It is not your turn. Currently it's %s's turn to play.";
    private final String currentTurnPlayerUsername;

    public NotYourTurnException(String currentTurnPlayerUsername) {
        super(String.format(MESSAGE_TEMPLATE, currentTurnPlayerUsername));
        this.currentTurnPlayerUsername = currentTurnPlayerUsername;
    }
}
