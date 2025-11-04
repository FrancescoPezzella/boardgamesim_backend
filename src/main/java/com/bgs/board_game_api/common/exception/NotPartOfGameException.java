package com.bgs.board_game_api.common.exception;

// Exception thrown when a user attempts to perform an action on a game session they are not part of.
public class NotPartOfGameException extends RuntimeException {

    public NotPartOfGameException(Long sessionId) {
        super("You are not part of game session " + sessionId);
    }
}
