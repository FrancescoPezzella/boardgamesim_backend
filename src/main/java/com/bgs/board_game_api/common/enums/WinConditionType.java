package com.bgs.board_game_api.common.enums;

public enum WinConditionType implements DisplayableEnum {
    REACH_END("Reach the end");
    //MOST_POINTS("Get the most amount of points");

    private final String displayName;

    WinConditionType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }
}
