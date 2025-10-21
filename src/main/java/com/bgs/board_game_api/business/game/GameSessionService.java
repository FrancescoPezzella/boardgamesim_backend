package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.domain.sessionDTO.*;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;

import java.util.List;

public interface GameSessionService {

    // Browse available sessions (lobby view) - optionally filter by gameId
    List<SessionData> getAvailableSessions(Long gameId);

    // Get session details
    SessionData getSession(long sessionId);

    // Get all sessions current user is participating in
    List<SessionData> getUserSessions();

    // Create session - current user becomes host and first player
    CreateSessionResponse createSession(CreateSessionRequest request);

    // Join session - adds current user as player
    JoinSessionResponse joinSession(long sessionId);

    // Leave session - removes current user, deletes session if host leaves
    void leaveSession(long sessionId);

    // Randomize turn order (host only)
    void randomizeTurnOrder(long sessionId);

    // Start session (host only)
    void startSession(long sessionId);

    // Helper method(s)
    // Clear all turn orders (when someone joins, leaves or when randomizing)
    void clearAllTurnOrders(long sessionId, List<GameSessionPlayerEntity> players);
}
