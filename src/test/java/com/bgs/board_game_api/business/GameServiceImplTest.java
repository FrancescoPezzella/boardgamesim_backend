package com.bgs.board_game_api.business;

import com.bgs.board_game_api.business.game.GameServiceImpl;
import com.bgs.board_game_api.domain.gameDTO.*;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.common.exception.ForbiddenException;
import com.bgs.board_game_api.common.exception.GameNotFoundException;
import com.bgs.board_game_api.persistence.GameRepository;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import com.bgs.board_game_api.common.enums.GameStatus;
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
class GameServiceImplTest {

        @Mock
        private GameRepository gameRepository;
        @Mock
        private GameTileRepository gameTileRepository;
        @Mock
        private GameSessionRepository gameSessionRepository;
        @Mock
        private UserRepository userRepository;
        @Mock
        private SecurityContext securityContext;
        @Mock
        private Authentication authentication;
        @Mock
        private UserDetails userDetails;

        @InjectMocks
        private GameServiceImpl gameService;

        private GameEntity testGame;
        private UserEntity testUser;
        private List<GameTileRequest> testTiles;

        @BeforeEach
        void setUp() {
                testUser = UserEntity.builder()
                                .id(1L)
                                .username("testuser")
                                .email("test@example.com")
                                .password("hashedpassword")
                                .build();

                testGame = GameEntity.builder()
                                .id(1L)
                                .gameName("Test Game")
                                .description("A test game")
                                .creator(testUser)
                                .createdAt(LocalDateTime.now())
                                .tiles(new ArrayList<>())
                                .build();

                testTiles = Arrays.asList(
                                GameTileRequest.builder()
                                                .position(0)
                                                .actionType(TileActionType.DEFAULT)
                                                .build(),
                                GameTileRequest.builder()
                                                .position(1)
                                                .actionType(TileActionType.DEFAULT)
                                                .build(),
                                GameTileRequest.builder()
                                                .position(2)
                                                .actionType(TileActionType.DEFAULT)
                                                .build(),
                                GameTileRequest.builder()
                                                .position(3)
                                                .actionType(TileActionType.DEFAULT)
                                                .build(),
                                GameTileRequest.builder()
                                                .position(4)
                                                .actionType(TileActionType.DEFAULT)
                                                .build());
        }

        @Test
        void createGame_ShouldCreateGame() {
                // Given
                CreateGameRequest request = CreateGameRequest.builder()
                                .gameName("Test Game")
                                .gameDescription("A test game")
                                .tiles(testTiles)
                                .build();

                SecurityContextHolder.setContext(securityContext);
                when(securityContext.getAuthentication()).thenReturn(authentication);
                when(authentication.isAuthenticated()).thenReturn(true);
                when(authentication.getPrincipal()).thenReturn(userDetails);
                when(userDetails.getUsername()).thenReturn("test@example.com");
                when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
                when(gameRepository.save(any(GameEntity.class))).thenReturn(testGame);

                // When
                CreateGameResponse response = gameService.createGame(request);

                // Then
                assertEquals(1L, response.getGameId());
                assertEquals("Test Game", response.getGameName());
                assertEquals("A test game", response.getGameDescription());
                assertEquals(1L, response.getCreatorId());
                verify(userRepository).findByEmail("test@example.com");
                verify(gameRepository).save(any(GameEntity.class));
        }

        @Test
        void createGame_WithNonExistentAuthenticatedUser_ShouldThrowException() {
                // Given
                CreateGameRequest request = CreateGameRequest.builder()
                                .gameName("Test Game")
                                .gameDescription("A test game")
                                .tiles(testTiles)
                                .build();

                SecurityContextHolder.setContext(securityContext);
                when(securityContext.getAuthentication()).thenReturn(authentication);
                when(authentication.isAuthenticated()).thenReturn(true);
                when(authentication.getPrincipal()).thenReturn(userDetails);
                when(userDetails.getUsername()).thenReturn("nonexistent@example.com");
                when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

                // When & Then
                assertThrows(IllegalStateException.class, () -> gameService.createGame(request));
                verify(userRepository).findByEmail("nonexistent@example.com");
        }

        @Test
        void getGame_ShouldReturnGame() {
                // Given
                when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));

                // When
                GameData gameData = gameService.getGame(1L);

                // Then
                assertEquals(1L, gameData.getGameId());
                assertEquals("Test Game", gameData.getGameName());
        }

        @Test
        void getGame_WithInvalidId_ShouldThrowException() {
                // Given
                when(gameRepository.findById(999L)).thenReturn(Optional.empty());

                // When & Then
                assertThrows(GameNotFoundException.class, () -> gameService.getGame(999L));
        }

        @Test
        void getAllGames_ShouldReturnAllGames() {
                // Given
                UserEntity user2 = UserEntity.builder()
                                .id(2L)
                                .username("user2")
                                .email("user2@test.com")
                                .build();

                GameEntity game2 = GameEntity.builder()
                                .id(2L)
                                .gameName("Game 2")
                                .description("Another game")
                                .creator(user2)
                                .createdAt(LocalDateTime.now())
                                .tiles(new ArrayList<>())
                                .build();

                List<GameEntity> games = Arrays.asList(testGame, game2);
                when(gameRepository.findAll()).thenReturn(games);

                GetAllGamesRequest request = GetAllGamesRequest.builder().build();

                // When
                GetAllGamesResponse response = gameService.getGames(request);

                // Then
                assertEquals(2, response.getGames().size());
                assertEquals(2, response.getTotalCount());
                assertEquals("Test Game", response.getGames().get(0).getGameName());
                assertEquals("Game 2", response.getGames().get(1).getGameName());
        }

        @Test
        void updateGame_ShouldUpdateGame() {
                // Given
                UpdateGameRequest request = UpdateGameRequest.builder()
                                .id(1L)
                                .gameName("Updated Game")
                                .gameDescription("Updated description")
                                .tiles(testTiles)
                                .build();

                SecurityContextHolder.setContext(securityContext);
                when(securityContext.getAuthentication()).thenReturn(authentication);
                when(authentication.isAuthenticated()).thenReturn(true);
                when(authentication.getPrincipal()).thenReturn(userDetails);
                when(userDetails.getUsername()).thenReturn("test@example.com");
                when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
                when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));
                when(gameSessionRepository.findByGame_IdAndStatusIn(any(), any())).thenReturn(new ArrayList<>());
                when(gameRepository.save(any(GameEntity.class))).thenReturn(testGame);

                // When
                gameService.updateGame(request);

                // Then
                verify(gameRepository).findById(1L);
                verify(gameRepository).save(any(GameEntity.class));
                verify(gameTileRepository).deleteAll(any());
        }

        @Test
        void updateGame_WithNonExistentGame_ShouldThrowException() {
                // Given
                UpdateGameRequest request = UpdateGameRequest.builder()
                                .id(999L)
                                .gameName("Updated Game")
                                .gameDescription("Updated description")
                                .tiles(testTiles)
                                .build();

                SecurityContextHolder.setContext(securityContext);
                when(securityContext.getAuthentication()).thenReturn(authentication);
                when(authentication.isAuthenticated()).thenReturn(true);
                when(authentication.getPrincipal()).thenReturn(userDetails);
                when(userDetails.getUsername()).thenReturn("test@example.com");
                when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
                when(gameRepository.findById(999L)).thenReturn(Optional.empty());

                // When & Then
                assertThrows(GameNotFoundException.class, () -> gameService.updateGame(request));
        }

        @Test
        void updateGame_WithUnauthorizedUser_ShouldThrowForbiddenException() {
                // Given
                UpdateGameRequest request = UpdateGameRequest.builder()
                                .id(1L)
                                .gameName("Updated Game")
                                .gameDescription("Updated description")
                                .tiles(testTiles)
                                .build();

                UserEntity differentUser = UserEntity.builder()
                                .id(2L)
                                .username("otheruser")
                                .email("other@example.com")
                                .build();

                SecurityContextHolder.setContext(securityContext);
                when(securityContext.getAuthentication()).thenReturn(authentication);
                when(authentication.isAuthenticated()).thenReturn(true);
                when(authentication.getPrincipal()).thenReturn(userDetails);
                when(userDetails.getUsername()).thenReturn("other@example.com");
                when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(differentUser));
                when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));

                // When & Then
                assertThrows(ForbiddenException.class, () -> gameService.updateGame(request));
        }

        @Test
        void deleteGame_ShouldDeleteGame() {
                // Given
                long gameId = 1L;

                SecurityContextHolder.setContext(securityContext);
                when(securityContext.getAuthentication()).thenReturn(authentication);
                when(authentication.isAuthenticated()).thenReturn(true);
                when(authentication.getPrincipal()).thenReturn(userDetails);
                when(userDetails.getUsername()).thenReturn("test@example.com");
                when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
                when(gameRepository.findById(gameId)).thenReturn(Optional.of(testGame));
                when(gameSessionRepository.findByGame_IdAndStatusIn(any(), any())).thenReturn(new ArrayList<>());

                // When
                gameService.deleteGame(gameId);

                // Then
                verify(gameRepository).deleteById(gameId);
        }

        @Test
        void deleteGame_WithUnauthorizedUser_ShouldThrowForbiddenException() {
                // Given
                long gameId = 1L;

                UserEntity differentUser = UserEntity.builder()
                                .id(2L)
                                .username("otheruser")
                                .email("other@example.com")
                                .build();

                SecurityContextHolder.setContext(securityContext);
                when(securityContext.getAuthentication()).thenReturn(authentication);
                when(authentication.isAuthenticated()).thenReturn(true);
                when(authentication.getPrincipal()).thenReturn(userDetails);
                when(userDetails.getUsername()).thenReturn("other@example.com");
                when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(differentUser));
                when(gameRepository.findById(gameId)).thenReturn(Optional.of(testGame));

                // When & Then
                assertThrows(ForbiddenException.class, () -> gameService.deleteGame(gameId));
        }

        @Test
        void deleteGame_WithActiveSessions_ShouldThrowException() {
                // Given
                long gameId = 1L;

                // Create a mock active session
                GameSessionEntity activeSession = GameSessionEntity.builder()
                                .id(1L)
                                .sessionName("Active Session")
                                .status(GameStatus.NOT_STARTED)
                                .build();

                SecurityContextHolder.setContext(securityContext);
                when(securityContext.getAuthentication()).thenReturn(authentication);
                when(authentication.isAuthenticated()).thenReturn(true);
                when(authentication.getPrincipal()).thenReturn(userDetails);
                when(userDetails.getUsername()).thenReturn("test@example.com");
                when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
                when(gameRepository.findById(gameId)).thenReturn(Optional.of(testGame));
                when(gameSessionRepository.findByGame_IdAndStatusIn(any(), any()))
                                .thenReturn(Arrays.asList(activeSession));

                // When & Then
                IllegalStateException exception = assertThrows(IllegalStateException.class,
                                () -> gameService.deleteGame(gameId));

                assertTrue(exception.getMessage().contains("Cannot delete game while active game sessions exist"));
        }

        @Test
        void updateGame_WithActiveSessions_ShouldThrowException() {
                // Given
                UpdateGameRequest request = UpdateGameRequest.builder()
                                .id(1L)
                                .gameName("Updated Game")
                                .gameDescription("Updated description")
                                .tiles(testTiles)
                                .build();

                // Create a mock active session
                GameSessionEntity activeSession = GameSessionEntity.builder()
                                .id(1L)
                                .sessionName("Active Session")
                                .status(GameStatus.IN_PROGRESS)
                                .build();

                SecurityContextHolder.setContext(securityContext);
                when(securityContext.getAuthentication()).thenReturn(authentication);
                when(authentication.isAuthenticated()).thenReturn(true);
                when(authentication.getPrincipal()).thenReturn(userDetails);
                when(userDetails.getUsername()).thenReturn("test@example.com");
                when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
                when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));
                when(gameSessionRepository.findByGame_IdAndStatusIn(any(), any()))
                                .thenReturn(Arrays.asList(activeSession));

                // When & Then
                IllegalStateException exception = assertThrows(IllegalStateException.class,
                                () -> gameService.updateGame(request));

                assertTrue(exception.getMessage().contains("Cannot update game while active game sessions exist"));
        }
}
