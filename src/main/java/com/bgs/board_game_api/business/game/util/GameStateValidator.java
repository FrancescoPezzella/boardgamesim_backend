package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.business.user.GetUserEmail;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.exception.AuthenticatedUserNotFoundException;
import com.bgs.board_game_api.common.exception.GameStateNotFoundException;
import com.bgs.board_game_api.common.exception.NotPartOfGameException;
import com.bgs.board_game_api.common.exception.NotYourTurnException;
import com.bgs.board_game_api.common.exception.SessionNotFoundException;
import com.bgs.board_game_api.common.exception.WrongGamePhaseException;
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
    private final GameSessionPlayerRepository playerRepository;

    public GameContext validateAndLoadGameContext(long sessionId, GamePhase requiredPhase) {
        // Get current user and validate they're authenticated
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(AuthenticatedUserNotFoundException::new);

        // Load session and validate it exists
        GameSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId));

        // Validate game is in progress
        if (session.getStatus() != GameStatus.IN_PROGRESS) {
            throw new IllegalStateException("Game has already finished");
        }

        // Validate user is part of this game session
        boolean isPartOfGame = playerRepository.existsBySession_IdAndUser_Id(sessionId, currentUser.getId());

        if (!isPartOfGame) {
            throw new NotPartOfGameException(sessionId);
        }

        // Load game state
        GameStateEntity gameState = gameStateRepository.findBySession_Id(sessionId)
                .orElseThrow(() -> new GameStateNotFoundException(sessionId));

        // Validate it's the player's turn
        UserEntity currentTurnPlayer = gameState.getCurrentTurnPlayer().getUser();
        if (!currentTurnPlayer.getId().equals(currentUser.getId())) {
            String currentTurnPlayerUsername = currentTurnPlayer.getUsername();
            throw new NotYourTurnException(currentTurnPlayerUsername);
        }

        // Validate phase matches requirement
        GamePhase currentPhase = gameState.getGamePhase();
        if (currentPhase != requiredPhase) {
            throw new WrongGamePhaseException(requiredPhase, currentPhase);
        }

        return new GameContext(session, gameState);
    }

}
