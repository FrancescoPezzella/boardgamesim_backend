package com.bgs.board_game_api.common.exception;

import com.bgs.board_game_api.common.enums.GamePhase;

// Exception thrown when a user attempts an action that doesn't match the current game phase.
public class WrongGamePhaseException extends RuntimeException {

    public WrongGamePhaseException(GamePhase expectedPhase, GamePhase currentPhase) {
        super(buildUserFriendlyMessage(expectedPhase, currentPhase));
    }

    private static String buildUserFriendlyMessage(GamePhase expectedPhase, GamePhase currentPhase) {
        String expectedAction = getPhaseActionMessage(expectedPhase);
        String currentAction = getCurrentPhaseMessage(currentPhase);
        return String.format("It's time to %s, not %s. Please %s first.",
                expectedAction, currentAction, expectedAction);
    }

    private static String getPhaseActionMessage(GamePhase phase) {
        return switch (phase) {
            case ROLLING -> "roll the dice";
            case MOVING -> "move your player";
            case ACTION_RESOLVING -> "resolve the tile action";
        };
    }

    private static String getCurrentPhaseMessage(GamePhase phase) {
        return switch (phase) {
            case ROLLING -> "roll";
            case MOVING -> "move";
            case ACTION_RESOLVING -> "resolve an action";
        };
    }
}
