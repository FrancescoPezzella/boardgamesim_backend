package com.bgs.board_game_api.common.exception;

import lombok.Getter;

@Getter
public class UserNotFoundException extends RuntimeException {
    private static final String MESSAGE_TEMPLATE = "User with ID %d not found";
    private final Long userId;

    public UserNotFoundException(Long userId) {
        super(String.format(MESSAGE_TEMPLATE, userId));
        this.userId = userId;
    }

    public UserNotFoundException(String message) {
        super(message);
        this.userId = null;
    }
}
