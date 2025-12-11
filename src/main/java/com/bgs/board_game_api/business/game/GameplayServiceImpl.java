package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.business.game.util.*;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.common.websocket.WebSocketSessionManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.bgs.board_game_api.dto.gameplay.*;
import com.bgs.board_game_api.dto.session.SessionDto;
import com.bgs.board_game_api.mapper.GameSessionMapper;
import com.bgs.board_game_api.mapper.GameStateMapper;
import com.bgs.board_game_api.persistence.*;
import com.bgs.board_game_api.persistence.entity.*;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    private final TileActionResolver tileActionResolver;
    private final GameplayMessageBuilder gameplayMessageBuilder;

    private final GameStateRepository gameStateRepository;
    private final GameSessionPlayerRepository playerRepository;
    private final GameSessionRepository sessionRepository;
    private final WebSocketSessionManager webSocketSessionManager;
    private final ObjectMapper objectMapper;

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

        // Build message for WebSocket broadcast
        String message = "Dice rolled: " + diceRoll;

        // Broadcast game state update via WebSocket with message
        try {
            GameStateDto gameStateDto = GameStateMapper.toDto(gameState);
            Map<String, Object> wsMessage = new HashMap<>();
            wsMessage.put("type", "GAME_STATE_UPDATE");
            wsMessage.put("data", gameStateDto);
            wsMessage.put("message", message);
            String jsonMessage = objectMapper.writeValueAsString(wsMessage);
            webSocketSessionManager.broadcastToSession(sessionId, jsonMessage);
        } catch (Exception e) {
            // Log error but don't fail the roll operation
            // WebSocket broadcast is best-effort
        }

        return RollDiceResponse.builder()
                .diceRoll(diceRoll)
                .gameState(GameStateMapper.toDto(gameState))
                .gameFinishedDto(GameSessionMapper.toFinishedDto(session))
                .message(message)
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

        // Track actions that occurred for response
        TileActionType lastActionType = null;
        String cardMessage = null;
        List<Integer> positionProgression = new ArrayList<>();
        positionProgression.add(currentPosition); // Start position
        positionProgression.add(newPosition); // Initial dice roll position

        // If game not finished, resolve all actions recursively
        if (!gameFinished) {
            TileActionResolver.ActionResolutionResult resolutionResult = tileActionResolver
                    .resolveAllActionsRecursively(
                            session, gameState, newPosition, positionProgression);
            lastActionType = resolutionResult.actionType();
            cardMessage = resolutionResult.cardMessage();

            // Check if turn needs to be advanced
            // ROLL_AGAIN: already set phase to ROLLING, same player, don't advance
            // DRAW_CARD: already advanced turn in resolveAllActionsRecursively
            // DEFAULT or no action: advance turn
            // Other actions (TELEPORT, MOVE_FORWARD, MOVE_BACK): advance turn if no chained
            // actions remain
            // If game finished during action resolution, don't advance turn
            if (session.getStatus() != GameStatus.FINISHED
                    && lastActionType != TileActionType.ROLL_AGAIN
                    && lastActionType != TileActionType.DRAW_CARD
                    && gameState.getGamePhase() != GamePhase.ROLLING) {
                turnAdvancer.advanceTurn(session, gameState);
            }
        } else {
            // Game finished, advance turn to reset state
            turnAdvancer.advanceTurn(session, gameState);
        }

        gameStateRepository.save(gameState);

        // Build response message with tile progression (before broadcast so it can be included)
        String message;
        if (gameFinished) {
            message = "Game finished! Winner: " + currentPlayer.getUser().getUsername();
        } else {
            // Build progression message: "Moved to Tile 1 > Moved to Tile 4"
            message = gameplayMessageBuilder.buildPositionProgressionMessage(positionProgression, cardMessage);
        }

        // Broadcast both game state and session updates via WebSocket
        // Session update is needed because player positions are stored in SessionDto
        try {
            // Broadcast game state update (turn, phase, dice roll) with message
            GameStateDto gameStateDto = GameStateMapper.toDto(gameState);
            Map<String, Object> gameStateMessage = new HashMap<>();
            gameStateMessage.put("type", "GAME_STATE_UPDATE");
            gameStateMessage.put("data", gameStateDto);
            gameStateMessage.put("message", message);
            String gameStateJson = objectMapper.writeValueAsString(gameStateMessage);
            webSocketSessionManager.broadcastToSession(sessionId, gameStateJson);

            // Broadcast session update (player positions)
            // Reload session to get updated player positions
            GameSessionEntity updatedSession = sessionRepository.findById(sessionId)
                    .orElseThrow(() -> new IllegalArgumentException("Session not found"));
            SessionDto sessionDto = GameSessionMapper.toDto(updatedSession);
            Map<String, Object> sessionMessage = new HashMap<>();
            sessionMessage.put("type", "SESSION_UPDATE");
            sessionMessage.put("data", sessionDto);
            String sessionJson = objectMapper.writeValueAsString(sessionMessage);
            webSocketSessionManager.broadcastToSession(sessionId, sessionJson);
        } catch (Exception e) {
            // Log error but don't fail the move operation
            // WebSocket broadcast is best-effort
        }

        // Get final position (last in progression)
        int finalPosition = positionProgression.isEmpty()
                ? newPosition
                : positionProgression.getLast();

        return MovePlayerResponse.builder()
                .newPosition(finalPosition)
                .tileActionType(lastActionType)
                .tileActionValue(null)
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
