package com.bgs.board_game_api.business;

import com.bgs.board_game_api.business.game.GameSessionServiceImpl;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.WinConditionType;
import com.bgs.board_game_api.common.exception.ForbiddenException;
import com.bgs.board_game_api.common.exception.GameNotFoundException;
import com.bgs.board_game_api.domain.sessionDTO.*;
import com.bgs.board_game_api.persistence.GameRepository;
import com.bgs.board_game_api.persistence.GameSessionPlayerRepository;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.*;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSessionServiceImplTest {

    @Mock
    private GameSessionRepository sessionRepository;
    @Mock
    private GameSessionPlayerRepository playerRepository;
    @Mock
    private GameRepository gameRepository;
    @Mock
    private UserRepository userRepository;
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
                .turnNumber(0)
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
        List<SessionData> sessions = sessionService.getAvailableSessions(null);

        // Then
        assertEquals(1, sessions.size());
        assertEquals(1L, sessions.get(0).getSessionId());
    }

    @Test
    void getAvailableSessions_WithGameIdFilter_ShouldReturnFilteredSessions() {
        // Given
        when(sessionRepository.findByGame_IdAndStatus(1L, GameStatus.NOT_STARTED))
                .thenReturn(Arrays.asList(testSession));
        when(playerRepository.countBySession_Id(1L)).thenReturn(1L);

        // When
        List<SessionData> sessions = sessionService.getAvailableSessions(1L);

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
        SessionData sessionData = sessionService.getSession(1L);

        // Then
        assertEquals(1L, sessionData.getSessionId());
        assertEquals("Test Session", sessionData.getSessionName());
        assertEquals(GameStatus.NOT_STARTED, sessionData.getStatus());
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
        when(playerRepository.findByUser_Id(1L)).thenReturn(Arrays.asList(hostPlayer));

        // When
        List<SessionData> sessions = sessionService.getUserSessions();

        // Then
        assertEquals(1, sessions.size());
        assertEquals(1L, sessions.get(0).getSessionId());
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

        // When
        JoinSessionResponse response = sessionService.joinSession(1L);

        // Then
        assertEquals(1L, response.getSessionId());
        assertEquals(2, response.getCurrentPlayerCount());
        verify(playerRepository).save(any(GameSessionPlayerEntity.class));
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

        // When
        sessionService.leaveSession(1L);

        // Then
        verify(playerRepository).delete(testPlayer2);
        verify(sessionRepository, never()).delete(any());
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

    // SET PLAYER ORDER TESTS

    @Test
    void setPlayerOrder_AsHost_ShouldSetOrder() {
        // Given
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.findBySession_IdAndUser_Id(1L, 2L)).thenReturn(Optional.of(testPlayer2));
        when(playerRepository.countBySession_Id(1L)).thenReturn(2L);
        when(playerRepository.findBySession_IdOrderByPlayerOrderAsc(1L))
                .thenReturn(Arrays.asList(hostPlayer, testPlayer2));
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(testPlayer2);

        // When
        sessionService.setPlayerOrder(1L, 2L, 2);

        // Then
        verify(playerRepository).save(testPlayer2);
    }

    @Test
    void setPlayerOrder_AsNonHost_ShouldThrowForbiddenException() {
        // Given
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("player2@test.com");
        when(userRepository.findByEmail("player2@test.com")).thenReturn(Optional.of(player2));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));

        // When & Then
        assertThrows(ForbiddenException.class, () -> sessionService.setPlayerOrder(1L, 2L, 1));
    }

    @Test
    void setPlayerOrder_AfterSessionStarted_ShouldThrowException() {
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
        assertThrows(IllegalStateException.class, () -> sessionService.setPlayerOrder(1L, 2L, 1));
    }

    @Test
    void setPlayerOrder_WithInvalidOrder_ShouldThrowException() {
        // Given
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.findBySession_IdAndUser_Id(1L, 2L)).thenReturn(Optional.of(testPlayer2));

        // When & Then - Order less than 1
        assertThrows(IllegalArgumentException.class, () -> sessionService.setPlayerOrder(1L, 2L, 0));
    }

    @Test
    void setPlayerOrder_WithOrderExceedingPlayerCount_ShouldThrowException() {
        // Given
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("host@test.com");
        when(userRepository.findByEmail("host@test.com")).thenReturn(Optional.of(hostUser));
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(testSession));
        when(playerRepository.findBySession_IdAndUser_Id(1L, 2L)).thenReturn(Optional.of(testPlayer2));
        when(playerRepository.countBySession_Id(1L)).thenReturn(2L);

        // When & Then - Order 5 when only 2 players
        assertThrows(IllegalArgumentException.class, () -> sessionService.setPlayerOrder(1L, 2L, 5));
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

        // When
        sessionService.startSession(1L);

        // Then
        verify(sessionRepository).save(argThat(session -> session.getStatus() == GameStatus.IN_PROGRESS &&
                session.getTurnNumber() == 1 &&
                session.getCurrentTurnUser().equals(hostUser) &&
                session.getStartedAt() != null));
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
