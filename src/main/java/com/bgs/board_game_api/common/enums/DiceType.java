package com.bgs.board_game_api.common.enums;

public enum DiceType implements DisplayableEnum {
    D6("D6"),
    D3("D3"),
    D20("D20");

    private final String displayName;

    DiceType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }
}
