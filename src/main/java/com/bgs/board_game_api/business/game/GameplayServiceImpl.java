package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.business.game.util.GameContext;
import com.bgs.board_game_api.business.game.util.*;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.dto.gameplay.*;
import com.bgs.board_game_api.mapper.GameSessionMapper;
import com.bgs.board_game_api.mapper.GameStateMapper;
import com.bgs.board_game_api.persistence.*;
import com.bgs.board_game_api.persistence.entity.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class GameplayServiceImpl implements GameplayService {

    private final GameStateValidator gameStateValidator;
    private final DiceRoller diceRoller;
    private final GameBoardHelper gameBoardHelper;
    private final WinConditionHandler winConditionHandler;
    private final TurnAdvancer turnAdvancer;
    private final TileActionHandler tileActionHandler;

    private final GameStateRepository gameStateRepository;
    private final GameSessionPlayerRepository playerRepository;
    private final GameTileRepository tileRepository;
    private final CardDrawer cardDrawer;

    @Override
    @Transactional
    public RollDiceResponse rollDice(long sessionId) {
        GameContext context = gameStateValidator.validateAndLoadGameContext(sessionId, GamePhase.ROLLING);

        GameSessionEntity session = context.session();
        GameStateEntity gameState = context.gameState();

        // Roll dice based on game's dice type
        int diceRoll = diceRoller.rollDice(session.getGame().getDiceType());

        // Update game state
        gameState.setCurrentDiceRoll(diceRoll);
        gameState.setGamePhase(GamePhase.MOVING);
        gameStateRepository.save(gameState);

        return RollDiceResponse.builder()
                .diceRoll(diceRoll)
                .gameState(GameStateMapper.toDto(gameState))
                .gameFinishedDto(GameSessionMapper.toFinishedDto(session))
                .message("Dice rolled: " + diceRoll)
                .build();
    }

    @Override
    @Transactional
    public MovePlayerResponse movePlayer(long sessionId) {
        GameContext context = gameStateValidator.validateAndLoadGameContext(sessionId, GamePhase.MOVING);

        GameSessionEntity session = context.session();
        GameStateEntity gameState = context.gameState();

        // Validate dice was rolled
        if (gameState.getCurrentDiceRoll() == null) {
            throw new IllegalStateException("Must roll dice before moving");
        }

        GameSessionPlayerEntity currentPlayer = gameState.getCurrentTurnPlayer();
        int currentPosition = currentPlayer.getCurrentTilePosition();
        int diceRoll = gameState.getCurrentDiceRoll();
        int newPosition = currentPosition + diceRoll;

        int lastTilePosition = gameBoardHelper.getLastTilePosition(session.getGame().getId());

        // Cap position at last tile
        if (newPosition > lastTilePosition) {
            newPosition = lastTilePosition;
        }

        // Update player position
        currentPlayer.setCurrentTilePosition(newPosition);
        playerRepository.save(currentPlayer);

        // Check win condition
        boolean gameFinished = winConditionHandler.checkAndHandleWinCondition(session, currentPlayer, newPosition,
                lastTilePosition);

        // Get tile at new position to check for actions
        var tileOpt = tileRepository.findByGame_IdAndPosition(session.getGame().getId(), newPosition);
        TileActionType tileActionType = null;
        Integer tileActionValue = null;

        if (tileOpt.isPresent()) {
            GameTileEntity tile = tileOpt.get();
            tileActionType = tile.getActionType();
            tileActionValue = tile.getActionValue();

            // If tile has action and game not finished, set phase to ACTION_RESOLVING
            if (tileActionType != TileActionType.DEFAULT && !gameFinished) {
                gameState.setGamePhase(GamePhase.ACTION_RESOLVING);
                gameState.setPendingActionValue(tileActionValue);
            } else {
                // No action or game finished, advance turn
                turnAdvancer.advanceTurn(session, gameState);
            }
        } else {
            // Shouldn't happen, but if tile doesn't exist, advance turn
            turnAdvancer.advanceTurn(session, gameState);
        }

        gameStateRepository.save(gameState);

        // Build response
        String message = gameFinished
                ? "Game finished! Winner: " + currentPlayer.getUser().getUsername()
                : "Moved to position " + newPosition;

        return MovePlayerResponse.builder()
                .newPosition(newPosition)
                .tileActionType(tileActionType)
                .tileActionValue(tileActionValue)
                .gameState(GameStateMapper.toDto(gameState))
                .gameFinishedDto(GameSessionMapper.toFinishedDto(session))
                .message(message)
                .build();
    }

    @Override
    @Transactional
    public ResolveActionResponse resolveAction(long sessionId) {
        GameContext context = gameStateValidator.validateAndLoadGameContext(sessionId, GamePhase.ACTION_RESOLVING);

        GameSessionEntity session = context.session();
        GameStateEntity gameState = context.gameState();

        GameSessionPlayerEntity currentPlayer = gameState.getCurrentTurnPlayer();
        int currentPosition = currentPlayer.getCurrentTilePosition();

        // Get tile at current position
        var tileOpt = tileRepository.findByGame_IdAndPosition(session.getGame().getId(), currentPosition);

        if (tileOpt.isEmpty()) {
            throw new IllegalStateException("Tile not found at position: " + currentPosition);
        }

        GameTileEntity tile = tileOpt.get();
        TileActionType actionType = tile.getActionType();
        Integer actionValue = tile.getActionValue();
        String actionResult = null;

        // Handle different action types
        switch (actionType) {
            case DEFAULT:
                // Shouldn't happen in ACTION_RESOLVING phase, but handle gracefully
                turnAdvancer.advanceTurn(session, gameState);
                break;

            case TELEPORT:
                // Move to teleport target
                int teleportTarget = actionValue;
                currentPlayer.setCurrentTilePosition(teleportTarget);
                playerRepository.save(currentPlayer);

                // Check if new tile has action (recursive check)
                tileActionHandler.checkAndHandleTileAction(session, gameState, teleportTarget);
                break;

            case MOVE_FORWARD:
                // Move forward by actionValue
                int forwardAmount = actionValue;
                int newForwardPosition = currentPosition + forwardAmount;

                int lastTilePosition = gameBoardHelper.getLastTilePosition(session.getGame().getId());

                // Cap at last tile
                if (newForwardPosition > lastTilePosition) {
                    newForwardPosition = lastTilePosition;
                }

                currentPlayer.setCurrentTilePosition(newForwardPosition);
                playerRepository.save(currentPlayer);

                // Check win condition
                boolean forwardGameFinished = winConditionHandler.checkAndHandleWinCondition(session, currentPlayer,
                        newForwardPosition, lastTilePosition);

                if (!forwardGameFinished) {
                    // Check if new tile has action (recursive check)
                    tileActionHandler.checkAndHandleTileAction(session, gameState, newForwardPosition);
                }
                break;

            case MOVE_BACK:
                // Move back by actionValue
                int backAmount = actionValue;
                // Cap at first tile
                int newBackPosition = Math.max(0, currentPosition - backAmount);

                currentPlayer.setCurrentTilePosition(newBackPosition);
                playerRepository.save(currentPlayer);

                // Check if new tile has action (recursive check)
                tileActionHandler.checkAndHandleTileAction(session, gameState, newBackPosition);
                break;

            case ROLL_AGAIN:
                // Set phase back to ROLLING (same player)
                gameState.setGamePhase(GamePhase.ROLLING);
                gameState.setCurrentDiceRoll(null);
                break;

            case DRAW_CARD:
                // Draw a random card from the game's deck
                actionResult = cardDrawer.drawRandomCard(session, session.getGame().getDeck());
                // Advance turn after drawing card
                turnAdvancer.advanceTurn(session, gameState);
                break;

            default:
                // Unknown action type, just advance turn
                turnAdvancer.advanceTurn(session, gameState);
                break;
        }

        gameStateRepository.save(gameState);

        String message = actionResult != null ? "Drew card: " + actionResult : "Action resolved";

        return ResolveActionResponse.builder()
                .actionResult(actionResult)
                .gameState(GameStateMapper.toDto(gameState))
                .gameFinishedDto(GameSessionMapper.toFinishedDto(session))
                .message(message)
                .build();
    }

    @Override
    public GameStateDto getGameState(long sessionId) {
        GameStateEntity gameState = gameStateRepository.findBySession_Id(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Game state not found for session: " + sessionId));

        return GameStateMapper.toDto(gameState);
    }

}
