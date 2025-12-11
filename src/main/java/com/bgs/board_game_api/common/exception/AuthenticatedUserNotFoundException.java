package com.bgs.board_game_api.common.exception;

public class AuthenticatedUserNotFoundException extends RuntimeException {
    private static final String MESSAGE = "Authenticated user not found in database";

    public AuthenticatedUserNotFoundException() {
        super(MESSAGE);
    }
}
