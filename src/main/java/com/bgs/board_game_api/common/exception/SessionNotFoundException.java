package com.bgs.board_game_api.common.exception;

import lombok.Getter;

@Getter
public class SessionNotFoundException extends RuntimeException {
    private static final String MESSAGE_TEMPLATE = "Session not found with id: %d";
    private final Long sessionId;

    public SessionNotFoundException(Long sessionId) {
        super(String.format(MESSAGE_TEMPLATE, sessionId));
        this.sessionId = sessionId;
    }
}
