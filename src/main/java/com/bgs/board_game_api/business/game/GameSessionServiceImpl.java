package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.business.user.GetUserEmail;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.exception.ForbiddenException;
import com.bgs.board_game_api.common.exception.GameNotFoundException;
import com.bgs.board_game_api.common.websocket.WebSocketSessionManager;
import com.bgs.board_game_api.dto.session.CreateSessionRequest;
import com.bgs.board_game_api.dto.session.CreateSessionResponse;
import com.bgs.board_game_api.dto.session.JoinSessionResponse;
import com.bgs.board_game_api.dto.session.SessionDto;
import com.bgs.board_game_api.mapper.GameSessionMapper;
import com.bgs.board_game_api.persistence.*;
import com.bgs.board_game_api.persistence.entity.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class GameSessionServiceImpl implements GameSessionService {

    private final UserRepository userRepository;
    private final GameRepository gameRepository;
    private final GameSessionRepository sessionRepository;
    private final GameSessionPlayerRepository playerRepository;
    private final GameStateRepository gameStateRepository;
    private final WebSocketSessionManager webSocketSessionManager;
    private final ObjectMapper objectMapper;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<SessionDto> getAvailableSessions(Long gameId) {
        List<GameSessionEntity> sessions;

        if (gameId != null) {
            sessions = sessionRepository.findByGame_IdAndStatus(gameId, GameStatus.NOT_STARTED);
        } else {
            sessions = sessionRepository.findByStatus(GameStatus.NOT_STARTED);
        }

        return sessions.stream()
                .filter(session -> playerRepository.countBySession_Id(session.getId()) < session.getMaxPlayers())
                .map(GameSessionMapper::toDto)
                .toList();
    }

    @Override
    public SessionDto getSession(long sessionId) {
        GameSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + sessionId));

        return GameSessionMapper.toDto(session);
    }

    @Override
    public List<SessionDto> getUserSessions() {
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        List<GameSessionPlayerEntity> playerSessions = playerRepository.findByUser_Id(currentUser.getId());

        return playerSessions.stream()
                .map(GameSessionPlayerEntity::getSession)
                .map(GameSessionMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public CreateSessionResponse createSession(CreateSessionRequest request) {
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        GameEntity game = gameRepository.findById(request.getGameId())
                .orElseThrow(() -> new GameNotFoundException(request.getGameId()));

        // Validate player limits
        if (request.getMinPlayers() == null || request.getMinPlayers() < 1) {
            throw new IllegalArgumentException("Minimum players must be at least 1");
        }
        if (request.getMaxPlayers() == null || request.getMaxPlayers() < request.getMinPlayers()) {
            throw new IllegalArgumentException("Maximum players must be greater than or equal to minimum players");
        }
        if (request.getSessionName() == null || request.getSessionName().trim().isEmpty()) {
            throw new IllegalArgumentException("Session name cannot be empty");
        }

        // Create session
        GameSessionEntity session = GameSessionEntity.builder()
                .game(game)
                .host(currentUser)
                .sessionName(request.getSessionName())
                .minPlayers(request.getMinPlayers())
                .maxPlayers(request.getMaxPlayers())
                .build();

        GameSessionEntity savedSession = sessionRepository.save(session);

        // Host automatically joins the session
        GameSessionPlayerEntity hostPlayer = GameSessionPlayerEntity.builder()
                .session(savedSession)
                .user(currentUser)
                .currentTilePosition(null) // No position until a game is entered
                .playerOrder(null) // Order will be assigned later
                .build();

        playerRepository.save(hostPlayer);

        return CreateSessionResponse.builder()
                .sessionId(savedSession.getId())
                .sessionName(savedSession.getSessionName())
                .gameId(game.getId())
                .gameName(game.getGameName())
                .hostUserId(currentUser.getId())
                .minPlayers(savedSession.getMinPlayers())
                .maxPlayers(savedSession.getMaxPlayers())
                .createdAt(savedSession.getCreatedAt())
                .message("Session created successfully")
                .build();
    }

    @Override
    @Transactional
    public JoinSessionResponse joinSession(long sessionId) {
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        GameSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + sessionId));

        // Validate session state
        if (session.getStatus() != GameStatus.NOT_STARTED) {
            throw new IllegalStateException("Cannot join a session that has already started");
        }

        // Check if user already in session
        if (playerRepository.existsBySession_IdAndUser_Id(sessionId, currentUser.getId())) {
            throw new IllegalStateException("You are already in this session");
        }

        // Check if session is full
        long currentPlayerCount = playerRepository.countBySession_Id(sessionId);
        if (currentPlayerCount >= session.getMaxPlayers()) {
            throw new IllegalStateException("Session is full");
        }

        // Add player to session
        GameSessionPlayerEntity player = GameSessionPlayerEntity.builder()
                .session(session)
                .user(currentUser)
                .currentTilePosition(null) // No position until a game is entered
                .playerOrder(null) // Order will be assigned later
                .build();

        playerRepository.save(player);

        // Move this into another helper method?
        List<GameSessionPlayerEntity> players = playerRepository.findBySession_Id(sessionId);
        // Clear all existing player orders when someone joins/leaves
        clearAllTurnOrders(sessionId, players);

        // Broadcast session update via WebSocket with full session data
        try {
            // Reload session to get updated player list
            GameSessionEntity updatedSession = sessionRepository.findById(sessionId)
                    .orElseThrow(() -> new IllegalArgumentException("Session not found"));
            SessionDto sessionDto = GameSessionMapper.toDto(updatedSession);
            
            Map<String, Object> message = new HashMap<>();
            message.put("type", "SESSION_UPDATE");
            message.put("data", sessionDto);
            String jsonMessage = objectMapper.writeValueAsString(message);
            webSocketSessionManager.broadcastToSession(sessionId, jsonMessage);
        } catch (Exception e) {
            // Log error but don't fail the join operation
            // WebSocket broadcast is best-effort
        }

        return JoinSessionResponse.builder()
                .sessionId(sessionId)
                .currentPlayerCount((int) (currentPlayerCount + 1))
                .message("Successfully joined session")
                .build();
    }

    @Override
    @Transactional
    public void leaveSession(long sessionId) {
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        GameSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + sessionId));

        // Find player in session
        GameSessionPlayerEntity player = playerRepository.findBySession_IdAndUser_Id(sessionId, currentUser.getId())
                .orElseThrow(() -> new IllegalStateException("You are not in this session"));

        // If host leaves, delete entire session
        if (session.getHost().getId().equals(currentUser.getId())) {
            sessionRepository.delete(session);
            return;
        }

        // Remove player from session
        playerRepository.delete(player);

        // Move this into another helper method?
        List<GameSessionPlayerEntity> players = playerRepository.findBySession_Id(sessionId);
        // Clear all existing player orders when someone joins/leaves
        clearAllTurnOrders(sessionId, players);

        // Broadcast session update via WebSocket with full session data
        try {
            // Reload session to get updated player list
            GameSessionEntity updatedSession = sessionRepository.findById(sessionId)
                    .orElseThrow(() -> new IllegalArgumentException("Session not found"));
            SessionDto sessionDto = GameSessionMapper.toDto(updatedSession);
            
            Map<String, Object> message = new HashMap<>();
            message.put("type", "SESSION_UPDATE");
            message.put("data", sessionDto);
            String jsonMessage = objectMapper.writeValueAsString(message);
            webSocketSessionManager.broadcastToSession(sessionId, jsonMessage);
        } catch (Exception e) {
            // Log error but don't fail the leave operation
            // WebSocket broadcast is best-effort
        }
    }

    @Override
    @Transactional
    public void randomizeTurnOrder(long sessionId) {
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        GameSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + sessionId));

        // Only host can randomize turn order
        if (!session.getHost().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Only the host can randomize turn order");
        }

        // Session must not be started
        if (session.getStatus() != GameStatus.NOT_STARTED) {
            throw new IllegalStateException("Cannot randomize turn order after session has started");
        }

        // Get all players in the session
        List<GameSessionPlayerEntity> players = playerRepository.findBySession_Id(sessionId);

        if (players.isEmpty()) {
            throw new IllegalStateException("No players found in session");
        }

        // Step 1: Clear all existing player orders to avoid constraint violations
        // This step was moved into a helper class to let it be reused
        clearAllTurnOrders(sessionId, players);

        // Step 2: Shuffle the players list to randomize order
        Collections.shuffle(players);

        // Step 3: Assign turn orders starting from 1
        for (int i = 0; i < players.size(); i++) {
            players.get(i).setPlayerOrder(i + 1);
        }

        // Step 4: Save all players with their new orders in one batch operation
        playerRepository.saveAll(players);

        // Broadcast session update via WebSocket with updated turn orders
        try {
            // Reload session to get updated player list with new turn orders
            GameSessionEntity updatedSession = sessionRepository.findById(sessionId)
                    .orElseThrow(() -> new IllegalArgumentException("Session not found"));
            SessionDto sessionDto = GameSessionMapper.toDto(updatedSession);
            
            Map<String, Object> message = new HashMap<>();
            message.put("type", "SESSION_UPDATE");
            message.put("data", sessionDto);
            String jsonMessage = objectMapper.writeValueAsString(message);
            webSocketSessionManager.broadcastToSession(sessionId, jsonMessage);
        } catch (Exception e) {
            // Log error but don't fail the randomize operation
            // WebSocket broadcast is best-effort
        }
    }

    @Override
    @Transactional
    public void startSession(long sessionId) {
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        GameSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + sessionId));

        // Only host can start
        if (!session.getHost().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Only the host can start the session");
        }

        // Session must not be already started
        if (session.getStatus() != GameStatus.NOT_STARTED) {
            throw new IllegalStateException("Session has already started");
        }

        // Check minimum players
        long playerCount = playerRepository.countBySession_Id(sessionId);
        if (playerCount < session.getMinPlayers()) {
            throw new IllegalStateException("Cannot start session: need at least " + session.getMinPlayers() +
                    " players, but only " + playerCount + " have joined");
        }

        // Check all players have orders assigned
        List<GameSessionPlayerEntity> players = playerRepository.findBySession_Id(sessionId);
        boolean allPlayersHaveOrders = players.stream()
                .allMatch(p -> p.getPlayerOrder() != null);

        if (!allPlayersHaveOrders) {
            throw new IllegalStateException("Cannot start session: all players must have turn orders assigned");
        }

        // Find player with order 1 to set as current turn
        GameSessionPlayerEntity firstPlayer = players.stream()
                .filter(p -> p.getPlayerOrder() != null && p.getPlayerOrder() == 1)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No player assigned to order 1"));

        // Initialize all players at position 0
        for (GameSessionPlayerEntity player : players) {
            player.setCurrentTilePosition(0);
            playerRepository.save(player);
        }

        // Start the game session
        session.setStatus(GameStatus.IN_PROGRESS);
        session.setStartedAt(LocalDateTime.now());

        // Create the game state
        GameStateEntity gameState = GameStateEntity.builder()
                .session(session)
                .currentTurnPlayer(firstPlayer)
                .currentTurnNumber(1)
                .gamePhase(GamePhase.ROLLING)
                .build();

        sessionRepository.save(session);
        gameStateRepository.save(gameState);

        // Broadcast session update via WebSocket - session has started
        try {
            // Reload session to get updated status and game state
            GameSessionEntity updatedSession = sessionRepository.findById(sessionId)
                    .orElseThrow(() -> new IllegalArgumentException("Session not found"));
            SessionDto sessionDto = GameSessionMapper.toDto(updatedSession);
            
            Map<String, Object> message = new HashMap<>();
            message.put("type", "SESSION_UPDATE");
            message.put("data", sessionDto);
            String jsonMessage = objectMapper.writeValueAsString(message);
            webSocketSessionManager.broadcastToSession(sessionId, jsonMessage);
        } catch (Exception e) {
            // Log error but don't fail the start operation
            // WebSocket broadcast is best-effort
        }
    }

    @Override
    @Transactional
    public void clearAllTurnOrders(long sessionId, List<GameSessionPlayerEntity> players) {
        for (GameSessionPlayerEntity player : players) {
            player.setPlayerOrder(null);
            playerRepository.save(player);
        }
        // Force Hibernate to execute all pending updates immediately
        entityManager.flush();
    }

}
