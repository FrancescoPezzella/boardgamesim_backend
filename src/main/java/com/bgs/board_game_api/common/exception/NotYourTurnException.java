package com.bgs.board_game_api.common.exception;

// Exception thrown when a user attempts to perform an action when it's not their turn.
public class NotYourTurnException extends RuntimeException {

    public NotYourTurnException(String currentTurnPlayerUsername) {
        super("It is not your turn. Currently it's " + currentTurnPlayerUsername + "'s turn to play.");
    }
}
