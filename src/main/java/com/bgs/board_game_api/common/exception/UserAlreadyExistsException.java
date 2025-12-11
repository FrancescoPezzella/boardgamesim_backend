package com.bgs.board_game_api.common.exception;

import lombok.Getter;

@Getter
public class UserAlreadyExistsException extends RuntimeException {
    private static final String MESSAGE_TEMPLATE = "%s already %s";
    private final String field;
    private final String action;

    public UserAlreadyExistsException(String field, String action) {
        super(String.format(MESSAGE_TEMPLATE, field, action));
        this.field = field;
        this.action = action;
    }
}
