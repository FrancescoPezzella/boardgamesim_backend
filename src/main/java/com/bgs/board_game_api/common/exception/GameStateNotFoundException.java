package com.bgs.board_game_api.common.exception;

import lombok.Getter;

@Getter
public class GameStateNotFoundException extends RuntimeException {
    private static final String MESSAGE_TEMPLATE = "Game state not found for session: %d";
    private final Long sessionId;

    public GameStateNotFoundException(Long sessionId) {
        super(String.format(MESSAGE_TEMPLATE, sessionId));
        this.sessionId = sessionId;
    }
}
