package com.bgs.board_game_api.common.exception;

import lombok.Getter;

@Getter
public class NotPartOfGameException extends RuntimeException {
    private static final String MESSAGE_TEMPLATE = "You are not part of game session %d";
    private final Long sessionId;

    public NotPartOfGameException(Long sessionId) {
        super(String.format(MESSAGE_TEMPLATE, sessionId));
        this.sessionId = sessionId;
    }
}
