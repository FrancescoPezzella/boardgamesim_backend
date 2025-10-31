package com.bgs.board_game_api.common.enums;

public enum TileActionType implements DisplayableEnum {
    DEFAULT("Default"),
    MOVE_FORWARD("Move Forward"),
    MOVE_BACK("Move Back"),
    DRAW_CARD("Draw Card"),
    ROLL_AGAIN("Roll Again"),
    SKIP_TURN("Skip Turn"),
    TELEPORT("Teleport");

    private final String displayName;

    TileActionType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }
}
