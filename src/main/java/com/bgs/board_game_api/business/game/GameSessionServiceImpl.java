package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.business.user.LoginRateLimiter;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.exception.ForbiddenException;
import com.bgs.board_game_api.common.exception.GameNotFoundException;
import com.bgs.board_game_api.domain.sessionDTO.*;
import com.bgs.board_game_api.persistence.GameRepository;
import com.bgs.board_game_api.persistence.GameSessionPlayerRepository;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class GameSessionServiceImpl implements GameSessionService {
    private final GameSessionRepository sessionRepository;
    private final GameSessionPlayerRepository playerRepository;
    private final GameRepository gameRepository;
    private final UserRepository userRepository;

    @Override
    public List<SessionData> getAvailableSessions(Long gameId) {
        List<GameSessionEntity> sessions;

        if (gameId != null) {
            sessions = sessionRepository.findByGame_IdAndStatus(gameId, GameStatus.NOT_STARTED);
        } else {
            sessions = sessionRepository.findByStatus(GameStatus.NOT_STARTED);
        }

        return sessions.stream()
                .filter(session -> playerRepository.countBySession_Id(session.getId()) < session.getMaxPlayers())
                .map(GameSessionDataConverter::convert)
                .collect(Collectors.toList());
    }

    @Override
    public SessionData getSession(long sessionId) {
        GameSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + sessionId));

        return GameSessionDataConverter.convert(session);
    }

    @Override
    public List<SessionData> getUserSessions() {
        String currentUserEmail = LoginRateLimiter.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        List<GameSessionPlayerEntity> playerSessions = playerRepository.findByUser_Id(currentUser.getId());

        return playerSessions.stream()
                .map(player -> player.getSession())
                .map(GameSessionDataConverter::convert)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CreateSessionResponse createSession(CreateSessionRequest request) {
        String currentUserEmail = LoginRateLimiter.getCurrentUserEmail();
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

        // Host automatically joins as first player (playerOrder will be set by host
        // later)
        GameSessionPlayerEntity hostPlayer = GameSessionPlayerEntity.builder()
                .session(savedSession)
                .user(currentUser)
                .currentTilePosition(0) // Default starting position
                .playerOrder(null) // Host will assign order later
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
        String currentUserEmail = LoginRateLimiter.getCurrentUserEmail();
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
                .currentTilePosition(0) // Default starting position
                .playerOrder(null) // Host will assign order
                .build();

        playerRepository.save(player);

        return JoinSessionResponse.builder()
                .sessionId(sessionId)
                .currentPlayerCount((int) (currentPlayerCount + 1))
                .message("Successfully joined session")
                .build();
    }

    @Override
    @Transactional
    public void leaveSession(long sessionId) {
        String currentUserEmail = LoginRateLimiter.getCurrentUserEmail();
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
    }

    @Override
    @Transactional
    public void setPlayerOrder(long sessionId, long userId, int playerOrder) {
        String currentUserEmail = LoginRateLimiter.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        GameSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + sessionId));

        // Only host can set player order
        if (!session.getHost().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Only the host can set player order");
        }

        // Session must not be started
        if (session.getStatus() != GameStatus.NOT_STARTED) {
            throw new IllegalStateException("Cannot change player order after session has started");
        }

        // Find the player
        GameSessionPlayerEntity player = playerRepository.findBySession_IdAndUser_Id(sessionId, userId)
                .orElseThrow(() -> new IllegalArgumentException("User is not in this session"));

        // Validate player order
        if (playerOrder < 1) {
            throw new IllegalArgumentException("Player order must be at least 1");
        }

        long playerCount = playerRepository.countBySession_Id(sessionId);
        if (playerOrder > playerCount) {
            throw new IllegalArgumentException("Player order cannot exceed number of players");
        }

        // Check if order is already taken
        playerRepository.findBySession_IdOrderByPlayerOrderAsc(sessionId).stream()
                .filter(p -> !p.getId().equals(player.getId()))
                .filter(p -> p.getPlayerOrder() != null && p.getPlayerOrder().equals(playerOrder))
                .findFirst()
                .ifPresent(p -> {
                    throw new IllegalArgumentException("Player order " + playerOrder + " is already assigned");
                });

        player.setPlayerOrder(playerOrder);
        playerRepository.save(player);
    }

    @Override
    @Transactional
    public void startSession(long sessionId) {
        String currentUserEmail = LoginRateLimiter.getCurrentUserEmail();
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

        // Start the session
        session.setStatus(GameStatus.IN_PROGRESS);
        session.setStartedAt(LocalDateTime.now());
        session.setTurnNumber(1);
        session.setCurrentTurnUser(firstPlayer.getUser());

        sessionRepository.save(session);
    }
}
