package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.business.user.GetUserEmail;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.persistence.*;
import com.bgs.board_game_api.persistence.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GameStateValidator {

    private final UserRepository userRepository;
    private final GameSessionRepository sessionRepository;
    private final GameStateRepository gameStateRepository;

    public GameContext validateAndLoadGameContext(long sessionId, GamePhase requiredPhase) {
        // Get current user and validate they're authenticated
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        // Load session and validate it exists
        GameSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + sessionId));

        // Validate game is in progress
        if (session.getStatus() != GameStatus.IN_PROGRESS) {
            throw new IllegalStateException("Game has already finished");
        }

        // Load game state
        GameStateEntity gameState = gameStateRepository.findBySession_Id(sessionId)
                .orElseThrow(() -> new IllegalStateException("Game state not found for session: " + sessionId));

        // Validate it's the player's turn
        if (!gameState.getCurrentTurnPlayer().getUser().getId().equals(currentUser.getId())) {
            throw new IllegalStateException("It is not your turn");
        }

        // Validate phase matches requirement
        if (gameState.getGamePhase() != requiredPhase) {
            throw new IllegalStateException(
                    "Invalid phase. Expected: " + requiredPhase + ", Current: " + gameState.getGamePhase());
        }

        return new GameContext(session, gameState);
    }

}
