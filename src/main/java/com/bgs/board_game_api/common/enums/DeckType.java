package com.bgs.board_game_api.common.enums;

public enum DeckType implements DisplayableEnum {
    CUSTOM_DECK("Custom Deck"),
    MONOPOLY_DECK("Monopoly Deck"),
    GAME_OF_LIFE_DECK("Game of Life Deck");

    private final String displayName;

    DeckType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }
}
