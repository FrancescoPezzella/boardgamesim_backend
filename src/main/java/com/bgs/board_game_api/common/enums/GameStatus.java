package com.bgs.board_game_api.common.enums;

public enum GameStatus implements DisplayableEnum {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    FINISHED("Finished");

    private final String displayName;

    GameStatus(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }
}
