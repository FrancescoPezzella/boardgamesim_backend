package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.domain.sessionDTO.*;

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

    // Join session - adds current user as player (playerOrder is null until host
    // assigns)
    JoinSessionResponse joinSession(long sessionId);

    // Leave session - removes current user, deletes session if host leaves
    void leaveSession(long sessionId);

    // Set player order (host only) - assigns turn order to a player in the lobby
    void setPlayerOrder(long sessionId, long userId, int playerOrder);

    // Start session (host only) - validates min players met and all players have
    // orders assigned
    void startSession(long sessionId);
}
