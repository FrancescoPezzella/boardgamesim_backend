package com.bgs.board_game_api.common.enums;

public enum GamePhase implements DisplayableEnum {
    ROLLING("Rolling"),
    MOVING("Moving"),
    ACTION_RESOLVING("Action Resolving");

    private final String displayName;

    GamePhase(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }
}
