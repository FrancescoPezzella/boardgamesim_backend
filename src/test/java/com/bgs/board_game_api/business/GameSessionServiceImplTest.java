package com.bgs.board_game_api.business;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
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

import com.bgs.board_game_api.business.game.GameSessionServiceImpl;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.WinConditionType;
import com.bgs.board_game_api.common.exception.ForbiddenException;
import com.bgs.board_game_api.common.exception.GameNotFoundException;
import com.bgs.board_game_api.dto.session.*;
import com.bgs.board_game_api.persistence.GameRepository;
import com.bgs.board_game_api.persistence.GameSessionPlayerRepository;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.GameStateRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import com.bgs.board_game_api.persistence.entity.UserEntity;

import jakarta.persistence.EntityManager;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSessionServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private GameRepository gameRepository;
    @Mock
    private GameSessionRepository sessionRepository;
    @Mock
    private GameSessionPlayerRepository playerRepository;
    @Mock
    private GameStateRepository gameStateRepository;
    @Mock
    private EntityManager entityManager;
    @Mock
    private SecurityContext securityContext;
    @Mock
    private Authentication authentication;
    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private GameSessionServiceImpl sessionService;

    private UserEntity hostUser;
    private UserEntity player2;
    private GameEntity testGame;
    private GameSessionEntity testSession;
    private GameSessionPlayerEntity hostPlayer;
    private GameSessionPlayerEntity testPlayer2;

    @BeforeEach
    void setUp() {
        hostUser = UserEntity.builder()
                .id(1L)
                .username("host")
                .email("host@test.com")
                .password("password")
                .build();

        player2 = UserEntity.builder()
                .id(2L)
                .username("player2")
                .email("player2@test.com")
                .password("password")
                .build();

        testGame = GameEntity.builder()
                .id(1L)
                .gameName("Test Game")
                .description("Test Description")
                .creator(hostUser)
                .winConditionType(WinConditionType.REACH_END)
                .createdAt(LocalDateTime.now())
                .tiles(new ArrayList<>())
                .build();

        testSession = GameSessionEntity.builder()
                .id(1L)
                .game(testGame)
                .host(hostUser)
                .sessionName("Test Session")
                .status(GameStatus.NOT_STARTED)
                .minPlayers(2)
                .maxPlayers(4)
                .createdAt(LocalDateTime.now())
                .players(new ArrayList<>())
                .build();

        hostPlayer = GameSessionPlayerEntity.builder()
                .id(1L)
                .session(testSession)
                .user(hostUser)
                .currentTilePosition(0)
                .playerOrder(null)
                .build();

        testPlayer2 = GameSessionPlayerEntity.builder()
                .id(2L)
                .session(testSession)
                .user(player2)
                .currentTilePosition(0)
                .playerOrder(null)
                .build();

        testSession.getPlayers().add(hostPlayer);
    }

    // CREATE SESSION TESTS

    @Test
    void createSession_ShouldCreateSessionAndAddHost() {
        // Given
        CreateSessionRequest request = CreateSessionRequest.builder()
                .gameId(1L)
                .sessionName("Friday Game Night")
                .minPlayers(2)
                .maxPlayers(4)
                .build();

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));
        when(sessionRepository.save(any(GameSessionEntity.class))).thenReturn(testSession);
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(hostPlayer);

        // When
        CreateSessionResponse response = sessionService.createSession(request);

        // Then
        assertEquals(1L, response.getSessionId());
        assertEquals("Test Session", response.getSessionName());
        assertEquals(1L, response.getGameId());
        assertEquals(1L, response.getHostUserId());
        assertEquals(2, response.getMinPlayers());
        assertEquals(4, response.getMaxPlayers());
        verify(sessionRepository).save(any(GameSessionEntity.class));
        verify(playerRepository).save(any(GameSessionPlayerEntity.class));
    }

    @Test
    void createSession_WithInvalidGameId_ShouldThrowException() {
        // Given
        CreateSessionRequest request = CreateSessionRequest.builder()
                .gameId(999L)
                .sessionName("Test Session")
                .minPlayers(2)
                .maxPlayers(4)
                .build();

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(gameRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(GameNotFoundException.class, () -> sessionService.createSession(request));
    }

    @Test
    void createSession_WithInvalidMinPlayers_ShouldThrowException() {
        // Given
        CreateSessionRequest request = CreateSessionRequest.builder()
                .gameId(1L)
                .sessionName("Test Session")
                .minPlayers(0)
                .maxPlayers(4)
                .build();

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> sessionService.createSession(request));
    }

    @Test
    void createSession_WithMaxLessThanMin_ShouldThrowException() {
        // Given
        CreateSessionRequest request = CreateSessionRequest.builder()
                .gameId(1L)
                .sessionName("Test Session")
                .minPlayers(4)
                .maxPlayers(2)
                .build();

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> sessionService.createSession(request));
    }

    @Test
    void createSession_WithEmptySessionName_ShouldThrowException() {
        // Given
        CreateSessionRequest request = CreateSessionRequest.builder()
                .gameId(1L)
                .sessionName("   ")
                .minPlayers(2)
                .maxPlayers(4)
                .build();

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> sessionService.createSession(request));
    }

    // GET AVAILABLE SESSIONS TESTS

    @Test
    void getAvailableSessions_ShouldReturnNotStartedSessionsNotFull() {
        // Given
        GameSessionEntity session2 = GameSessionEntity.builder()
                .id(2L)
                .game(testGame)
                .host(player2)
                .sessionName("Another Session")
                .status(GameStatus.NOT_STARTED)
                .maxPlayers(2)
                .build();

        when(sessionRepository.findByStatus(GameStatus.NOT_STARTED))
                .thenReturn(Arrays.asList(testSession, session2));
        when(playerRepository.countBySession_Id(1L)).thenReturn(1L);
        when(playerRepository.countBySession_Id(2L)).thenReturn(2L); // Full

        // When
        List<SessionDto> sessions = sessionService.getAvailableSessions(null);

        // Then
        assertEquals(1, sessions.size());
        assertEquals(1L, sessions.getFirst().getSessionId());
    }

    @Test
    void getAvailableSessions_WithGameIdFilter_ShouldReturnFilteredSessions() {
        // Given
        when(sessionRepository.findByGame_IdAndStatus(1L, GameStatus.NOT_STARTED))
                .thenReturn(Collections.singletonList(testSession));
        when(playerRepository.countBySession_Id(1L)).thenReturn(1L);

        // When
        List<SessionDto> sessions = sessionService.getAvailableSessions(1L);

        // Then
        assertEquals(1, sessions.size());
        verify(sessionRepository).findByGame_IdAndStatus(1L, GameStatus.NOT_STARTED);
    }

    // GET SESSION TESTS

    @Test
    void getSession_ShouldReturnSessionData() {
        // Given
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));

        // When
        SessionDto sessionDto = sessionService.getSession(1L);

        // Then
        assertEquals(1L, sessionDto.getSessionId());
        assertEquals("Test Session", sessionDto.getSessionName());
        assertEquals(GameStatus.NOT_STARTED, sessionDto.getStatus());
    }

    @Test
    void getSession_WithInvalidId_ShouldThrowException() {
        // Given
        when(sessionRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> sessionService.getSession(999L));
    }

    // GET USER SESSIONS TESTS

    @Test
    void getUserSessions_ShouldReturnUserSessions() {
        // Given
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(playerRepository.findByUser_Id(1L)).thenReturn(Collections.singletonList(hostPlayer));

        // When
        List<SessionDto> sessions = sessionService.getUserSessions();

        // Then
        assertEquals(1, sessions.size());
        assertEquals(1L, sessions.getFirst().getSessionId());
    }

    // JOIN SESSION TESTS

    @Test
    void joinSession_ShouldAddPlayerToSession() {
        // Given
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player2@test.com");
        when(userRepository.findByEmail("player2@test.com")).thenReturn(Optional.of(player2));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.existsBySession_IdAndUser_Id(1L, 2L)).thenReturn(false);
        when(playerRepository.countBySession_Id(1L)).thenReturn(1L);
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(testPlayer2);
        doNothing().when(entityManager).flush();

        // When
        JoinSessionResponse response = sessionService.joinSession(1L);

        // Then
        assertEquals(1L, response.getSessionId());
        assertEquals(2, response.getCurrentPlayerCount());
        verify(playerRepository).save(any(GameSessionPlayerEntity.class));
        verify(entityManager).flush();
    }

    @Test
    void joinSession_WhenAlreadyStarted_ShouldThrowException() {
        // Given
        testSession.setStatus(GameStatus.IN_PROGRESS);

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player2@test.com");
        when(userRepository.findByEmail("player2@test.com")).thenReturn(Optional.of(player2));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));

        // When & Then
        assertThrows(IllegalStateException.class, () -> sessionService.joinSession(1L));
    }

    @Test
    void joinSession_WhenAlreadyInSession_ShouldThrowException() {
        // Given
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player2@test.com");
        when(userRepository.findByEmail("player2@test.com")).thenReturn(Optional.of(player2));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.existsBySession_IdAndUser_Id(1L, 2L)).thenReturn(true);

        // When & Then
        assertThrows(IllegalStateException.class, () -> sessionService.joinSession(1L));
    }

    @Test
    void joinSession_WhenSessionFull_ShouldThrowException() {
        // Given
        testSession.setMaxPlayers(2);

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player2@test.com");
        when(userRepository.findByEmail("player2@test.com")).thenReturn(Optional.of(player2));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.existsBySession_IdAndUser_Id(1L, 2L)).thenReturn(false);
        when(playerRepository.countBySession_Id(1L)).thenReturn(2L);

        // When & Then
        assertThrows(IllegalStateException.class, () -> sessionService.joinSession(1L));
    }

    // LEAVE SESSION TESTS

    @Test
    void leaveSession_AsRegularPlayer_ShouldRemovePlayer() {
        // Given
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player2@test.com");
        when(userRepository.findByEmail("player2@test.com")).thenReturn(Optional.of(player2));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.findBySession_IdAndUser_Id(1L, 2L)).thenReturn(Optional.of(testPlayer2));
        doNothing().when(entityManager).flush();

        // When
        sessionService.leaveSession(1L);

        // Then
        verify(playerRepository).delete(testPlayer2);
        verify(sessionRepository, never()).delete(any());
        verify(entityManager).flush();
    }

    @Test
    void leaveSession_AsHost_ShouldDeleteEntireSession() {
        // Given
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.findBySession_IdAndUser_Id(1L, 1L)).thenReturn(Optional.of(hostPlayer));

        // When
        sessionService.leaveSession(1L);

        // Then
        verify(sessionRepository).delete(testSession);
        verify(playerRepository, never()).delete(any());
    }

    @Test
    void leaveSession_WhenNotInSession_ShouldThrowException() {
        // Given
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player2@test.com");
        when(userRepository.findByEmail("player2@test.com")).thenReturn(Optional.of(player2));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.findBySession_IdAndUser_Id(1L, 2L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalStateException.class, () -> sessionService.leaveSession(1L));
    }

    // START SESSION TESTS

    @Test
    void startSession_AsHost_ShouldStartSession() {
        // Given
        hostPlayer.setPlayerOrder(1);
        testPlayer2.setPlayerOrder(2);
        testSession.getPlayers().add(testPlayer2);

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.countBySession_Id(1L)).thenReturn(2L);
        when(playerRepository.findBySession_Id(1L)).thenReturn(Arrays.asList(hostPlayer, testPlayer2));
        when(sessionRepository.save(any(GameSessionEntity.class))).thenReturn(testSession);
        when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(new GameStateEntity());

        // When
        sessionService.startSession(1L);

        // Then
        verify(sessionRepository).save(argThat(session -> session.getStatus() == GameStatus.IN_PROGRESS &&
                session.getStartedAt() != null));

        // Verify GameStateEntity is created with correct properties
        verify(gameStateRepository).save(argThat(gameState ->
                gameState.getSession().equals(testSession) &&
                        gameState.getCurrentTurnPlayer().equals(hostPlayer) &&
                        gameState.getCurrentTurnNumber() == 1
        ));
    }

    @Test
    void startSession_AsNonHost_ShouldThrowForbiddenException() {
        // Given
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player2@test.com");
        when(userRepository.findByEmail("player2@test.com")).thenReturn(Optional.of(player2));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));

        // When & Then
        assertThrows(ForbiddenException.class, () -> sessionService.startSession(1L));
    }

    @Test
    void startSession_WhenAlreadyStarted_ShouldThrowException() {
        // Given
        testSession.setStatus(GameStatus.IN_PROGRESS);

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));

        // When & Then
        assertThrows(IllegalStateException.class, () -> sessionService.startSession(1L));
    }

    @Test
    void startSession_WithoutMinimumPlayers_ShouldThrowException() {
        // Given
        testSession.setMinPlayers(3);

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.countBySession_Id(1L)).thenReturn(2L);

        // When & Then
        assertThrows(IllegalStateException.class, () -> sessionService.startSession(1L));
    }

    @Test
    void startSession_WithoutAllPlayerOrdersSet_ShouldThrowException() {
        // Given
        hostPlayer.setPlayerOrder(1);
        testPlayer2.setPlayerOrder(null); // Not set
        testSession.getPlayers().add(testPlayer2);

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.countBySession_Id(1L)).thenReturn(2L);
        when(playerRepository.findBySession_Id(1L)).thenReturn(Arrays.asList(hostPlayer, testPlayer2));

        // When & Then
        assertThrows(IllegalStateException.class, () -> sessionService.startSession(1L));
    }

    @Test
    void startSession_WithoutPlayerOrder1_ShouldThrowException() {
        // Given
        hostPlayer.setPlayerOrder(2);
        testPlayer2.setPlayerOrder(3);
        testSession.getPlayers().add(testPlayer2);

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.countBySession_Id(1L)).thenReturn(2L);
        when(playerRepository.findBySession_Id(1L)).thenReturn(Arrays.asList(hostPlayer, testPlayer2));

        // When & Then
        assertThrows(IllegalStateException.class, () -> sessionService.startSession(1L));
    }

}
