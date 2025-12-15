package com.bgs.board_game_api.business.util;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import com.bgs.board_game_api.business.game.util.GameContext;
import com.bgs.board_game_api.business.game.util.GameStateValidator;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.exception.AuthenticatedUserNotFoundException;
import com.bgs.board_game_api.common.exception.NotPartOfGameException;
import com.bgs.board_game_api.common.exception.NotYourTurnException;
import com.bgs.board_game_api.common.exception.SessionNotFoundException;
import com.bgs.board_game_api.common.exception.WrongGamePhaseException;
import com.bgs.board_game_api.persistence.GameSessionPlayerRepository;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.GameStateRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import com.bgs.board_game_api.persistence.entity.UserEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameStateValidatorTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private GameSessionRepository sessionRepository;
    @Mock
    private GameStateRepository gameStateRepository;
    @Mock
    private GameSessionPlayerRepository playerRepository;
    @Mock
    private SecurityContext securityContext;
    @Mock
    private Authentication authentication;
    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private GameStateValidator gameStateValidator;

    private UserEntity currentUser;
    private GameSessionEntity testSession;
    private GameStateEntity testGameState;

    @BeforeEach
    void setUp() {
        currentUser = UserEntity.builder()
                .id(1L)
                .username("player1")
                .email("player1@test.com")
                .password("password")
                .build();

        testSession = GameSessionEntity.builder()
                .id(1L)
                .status(GameStatus.IN_PROGRESS)
                .build();

        GameSessionPlayerEntity currentPlayer = GameSessionPlayerEntity.builder()
                .id(1L)
                .session(testSession)
                .user(currentUser)
                .playerOrder(1)
                .build();

        testGameState = GameStateEntity.builder()
                .id(1L)
                .session(testSession)
                .currentTurnPlayer(currentPlayer)
                .gamePhase(GamePhase.ROLLING)
                .build();
    }

    @Test
    void validateAndLoadGameContext_ShouldReturnGameContext() {
        // Arrange
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player1@test.com");
        when(userRepository.findByEmail("player1@test.com")).thenReturn(Optional.of(currentUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.existsBySession_IdAndUser_Id(1L, 1L)).thenReturn(true);
        when(gameStateRepository.findBySession_Id(1L)).thenReturn(Optional.of(testGameState));

        // Act
        GameContext context = gameStateValidator.validateAndLoadGameContext(1L, GamePhase.ROLLING);

        // Assert
        assertNotNull(context);
        assertEquals(testSession, context.session());
        assertEquals(testGameState, context.gameState());
    }

    @Test
    void validateAndLoadGameContext_WhenUserNotFound_ShouldThrowException() {
        // Arrange
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player1@test.com");
        when(userRepository.findByEmail("player1@test.com")).thenReturn(Optional.empty());

        // Act & Assert
        AuthenticatedUserNotFoundException exception = assertThrows(AuthenticatedUserNotFoundException.class,
                () -> gameStateValidator.validateAndLoadGameContext(1L, GamePhase.ROLLING));
        assertEquals("Authenticated user not found in database", exception.getMessage());
    }

    @Test
    void validateAndLoadGameContext_WhenSessionNotFound_ShouldThrowException() {
        // Arrange
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player1@test.com");
        when(userRepository.findByEmail("player1@test.com")).thenReturn(Optional.of(currentUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        SessionNotFoundException exception = assertThrows(SessionNotFoundException.class,
                () -> gameStateValidator.validateAndLoadGameContext(1L, GamePhase.ROLLING));
        assertEquals("Session not found with id: 1", exception.getMessage());
        assertEquals(1L, exception.getSessionId());
    }

    @Test
    void validateAndLoadGameContext_WhenGameFinished_ShouldThrowException() {
        // Arrange
        testSession.setStatus(GameStatus.FINISHED);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player1@test.com");
        when(userRepository.findByEmail("player1@test.com")).thenReturn(Optional.of(currentUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> gameStateValidator.validateAndLoadGameContext(1L, GamePhase.ROLLING));
        assertEquals("Game has already finished", exception.getMessage());
    }

    @Test
    void validateAndLoadGameContext_WhenNotPartOfGame_ShouldThrowException() {
        // Arrange
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player1@test.com");
        when(userRepository.findByEmail("player1@test.com")).thenReturn(Optional.of(currentUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.existsBySession_IdAndUser_Id(1L, 1L)).thenReturn(false);

        // Act & Assert
        NotPartOfGameException exception = assertThrows(NotPartOfGameException.class,
                () -> gameStateValidator.validateAndLoadGameContext(1L, GamePhase.ROLLING));
        assertEquals("You are not part of game session 1", exception.getMessage());
    }

    @Test
    void validateAndLoadGameContext_WhenNotPlayersTurn_ShouldThrowException() {
        // Arrange
        UserEntity otherUser = UserEntity.builder()
                .id(2L)
                .username("player2")
                .email("p2@test.com")
                .build();
        GameSessionPlayerEntity otherPlayer = GameSessionPlayerEntity.builder()
                .id(2L)
                .session(testSession)
                .user(otherUser)
                .build();
        testGameState.setCurrentTurnPlayer(otherPlayer);

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player1@test.com");
        when(userRepository.findByEmail("player1@test.com")).thenReturn(Optional.of(currentUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.existsBySession_IdAndUser_Id(1L, 1L)).thenReturn(true);
        when(gameStateRepository.findBySession_Id(1L)).thenReturn(Optional.of(testGameState));

        // Act & Assert
        NotYourTurnException exception = assertThrows(NotYourTurnException.class,
                () -> gameStateValidator.validateAndLoadGameContext(1L, GamePhase.ROLLING));
        assertTrue(exception.getMessage().contains("It is not your turn"));
        assertTrue(exception.getMessage().contains("player2"));
        assertTrue(exception.getMessage().contains("turn to play"));
    }

    @Test
    void validateAndLoadGameContext_WhenWrongPhase_ShouldThrowException() {
        // Arrange
        testGameState.setGamePhase(GamePhase.MOVING); // Wrong phase
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player1@test.com");
        when(userRepository.findByEmail("player1@test.com")).thenReturn(Optional.of(currentUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.existsBySession_IdAndUser_Id(1L, 1L)).thenReturn(true);
        when(gameStateRepository.findBySession_Id(1L)).thenReturn(Optional.of(testGameState));

        // Act & Assert
        WrongGamePhaseException exception = assertThrows(WrongGamePhaseException.class,
                () -> gameStateValidator.validateAndLoadGameContext(1L, GamePhase.ROLLING));
        assertTrue(exception.getMessage().contains("roll"));
        assertTrue(exception.getMessage().contains("move"));
        assertTrue(exception.getMessage().contains("Please"));
    }

}
