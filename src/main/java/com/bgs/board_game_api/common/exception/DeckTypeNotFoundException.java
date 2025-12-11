package com.bgs.board_game_api.common.exception;

import lombok.Getter;

@Getter
public class DeckTypeNotFoundException extends RuntimeException {
    private static final String MESSAGE_TEMPLATE = "Deck type not found: %s";
    private final String deckType;

    public DeckTypeNotFoundException(String deckType) {
        super(String.format(MESSAGE_TEMPLATE, deckType));
        this.deckType = deckType;
    }
}
