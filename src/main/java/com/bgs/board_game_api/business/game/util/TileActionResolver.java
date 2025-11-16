package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.persistence.GameSessionPlayerRepository;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import com.bgs.board_game_api.persistence.entity.GameTileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TileActionResolver {

    private final GameTileRepository tileRepository;
    private final GameSessionPlayerRepository playerRepository;
    private final GameBoardHelper gameBoardHelper;
    private final WinConditionHandler winConditionHandler;
    private final CardDrawer cardDrawer;
    private final TurnAdvancer turnAdvancer;

    public record ActionResolutionResult(TileActionType actionType, String cardMessage) {
        public ActionResolutionResult(TileActionType actionType) {
            this(actionType, null);
        }
    }

    public ActionResolutionResult resolveAllActionsRecursively(GameSessionEntity session,
            GameStateEntity gameState, int position, List<Integer> positionProgression) {
        // Check if game is finished
        if (session.getStatus() == GameStatus.FINISHED) {
            return new ActionResolutionResult(null);
        }

        // Get tile at position
        Optional<GameTileEntity> tileOpt = tileRepository.findByGame_IdAndPosition(
                session.getGame().getId(), position);

        if (tileOpt.isEmpty()) {
            // No tile found, return default
            return new ActionResolutionResult(TileActionType.DEFAULT);
        }

        GameTileEntity tile = tileOpt.get();
        TileActionType actionType = tile.getActionType();
        Integer actionValue = tile.getActionValue();

        // If no action, return default
        if (actionType == TileActionType.DEFAULT) {
            return new ActionResolutionResult(TileActionType.DEFAULT);
        }

        GameSessionPlayerEntity currentPlayer = gameState.getCurrentTurnPlayer();

        // Handle different action types
        return switch (actionType) {
            case TELEPORT -> handleTeleport(session, gameState, positionProgression, actionValue,
                    currentPlayer);
            case MOVE_FORWARD -> handleMoveForward(session, gameState, position, positionProgression, actionValue,
                    currentPlayer);
            case MOVE_BACK -> handleMoveBack(session, gameState, position, positionProgression, actionValue,
                    currentPlayer);
            case ROLL_AGAIN -> handleRollAgain(gameState);
            case DRAW_CARD -> handleDrawCard(session, gameState);
            default -> new ActionResolutionResult(TileActionType.DEFAULT);
        };
    }

    private ActionResolutionResult handleTeleport(GameSessionEntity session, GameStateEntity gameState,
            List<Integer> positionProgression, Integer actionValue, GameSessionPlayerEntity currentPlayer) {
        // Move to teleport target (default to 1 if null)
        int teleportTarget = actionValue != null ? actionValue : 1;
        currentPlayer.setCurrentTilePosition(teleportTarget);
        playerRepository.save(currentPlayer);

        // Track position progression
        positionProgression.add(teleportTarget);

        // Recursively resolve actions at new position, but return the original TELEPORT
        // action type
        ActionResolutionResult recursiveResult = resolveAllActionsRecursively(session, gameState, teleportTarget,
                positionProgression);
        return new ActionResolutionResult(TileActionType.TELEPORT, recursiveResult.cardMessage());
    }

    private ActionResolutionResult handleMoveForward(GameSessionEntity session, GameStateEntity gameState, int position,
            List<Integer> positionProgression, Integer actionValue, GameSessionPlayerEntity currentPlayer) {
        // Move forward by actionValue (default to 1 if null)
        int forwardAmount = actionValue != null ? actionValue : 1;
        int newForwardPosition = position + forwardAmount;

        int lastTilePosition = gameBoardHelper.getLastTilePosition(session.getGame().getId());

        // Cap at last tile
        if (newForwardPosition > lastTilePosition) {
            newForwardPosition = lastTilePosition;
        }

        currentPlayer.setCurrentTilePosition(newForwardPosition);
        playerRepository.save(currentPlayer);

        // Track position progression
        positionProgression.add(newForwardPosition);

        // Check win condition
        boolean forwardGameFinished = winConditionHandler.checkAndHandleWinCondition(
                session, currentPlayer, newForwardPosition, lastTilePosition);

        if (!forwardGameFinished) {
            // Recursively resolve actions at new position, but return the original
            // MOVE_FORWARD action type
            ActionResolutionResult recursiveResult = resolveAllActionsRecursively(session, gameState,
                    newForwardPosition, positionProgression);
            return new ActionResolutionResult(TileActionType.MOVE_FORWARD, recursiveResult.cardMessage());
        }
        return new ActionResolutionResult(TileActionType.MOVE_FORWARD);
    }

    private ActionResolutionResult handleMoveBack(GameSessionEntity session, GameStateEntity gameState, int position,
            List<Integer> positionProgression, Integer actionValue, GameSessionPlayerEntity currentPlayer) {
        // Move back by actionValue (default to 1 if null)
        int backAmount = actionValue != null ? actionValue : 1;
        // Cap at first tile
        int newBackPosition = Math.max(0, position - backAmount);

        currentPlayer.setCurrentTilePosition(newBackPosition);
        playerRepository.save(currentPlayer);

        // Track position progression
        positionProgression.add(newBackPosition);

        // Recursively resolve actions at new position, but return the original
        // MOVE_BACK action type
        ActionResolutionResult recursiveResult = resolveAllActionsRecursively(session, gameState, newBackPosition,
                positionProgression);
        return new ActionResolutionResult(TileActionType.MOVE_BACK, recursiveResult.cardMessage());
    }

    private ActionResolutionResult handleRollAgain(GameStateEntity gameState) {
        // Set phase back to ROLLING (same player, no turn advance)
        gameState.setGamePhase(com.bgs.board_game_api.common.enums.GamePhase.ROLLING);
        gameState.setCurrentDiceRoll(null);
        return new ActionResolutionResult(TileActionType.ROLL_AGAIN);
    }

    private ActionResolutionResult handleDrawCard(GameSessionEntity session, GameStateEntity gameState) {
        // Draw a random card from the game's deck
        String cardText = cardDrawer.drawRandomCard(session, session.getGame().getDeck());
        // Advance turn after drawing card
        turnAdvancer.advanceTurn(session, gameState);
        return new ActionResolutionResult(TileActionType.DRAW_CARD, cardText);
    }
}
