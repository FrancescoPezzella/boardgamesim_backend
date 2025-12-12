package com.bgs.board_game_api.business.game;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.bgs.board_game_api.common.exception.AuthenticatedUserNotFoundException;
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

import com.bgs.board_game_api.business.game.util.GameCreationTileValidator;
import com.bgs.board_game_api.common.enums.DeckType;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.common.exception.ForbiddenException;
import com.bgs.board_game_api.common.exception.GameNotFoundException;
import com.bgs.board_game_api.dto.game.*;
import com.bgs.board_game_api.persistence.DeckRepository;
import com.bgs.board_game_api.persistence.GameRepository;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameServiceImplTest {

        @Mock
        private GameCreationTileValidator gameCreationTileValidator;
        @Mock
        private UserRepository userRepository;
        @Mock
        private GameRepository gameRepository;
        @Mock
        private GameTileRepository gameTileRepository;
        @Mock
        private GameSessionRepository gameSessionRepository;
        @Mock
        private DeckRepository deckRepository;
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
        private DeckEntity testDeck;
        private List<GameTileDto> testTiles;

        @BeforeEach
        void setUp() {
                testUser = UserEntity.builder()
                                .id(1L)
                                .username("testuser")
                                .email("test@example.com")
                                .password("hashedpassword")
                                .build();

                testDeck = DeckEntity.builder()
                                .id(1L)
                                .deckType(DeckType.CUSTOM_DECK)
                                .displayName("Custom Deck")
                                .build();

                testGame = GameEntity.builder()
                                .id(1L)
                                .gameName("Test Game")
                                .description("A test game")
                                .creator(testUser)
                                .deck(testDeck)
                                .diceType(com.bgs.board_game_api.common.enums.DiceType.D6)
                                .winConditionType(com.bgs.board_game_api.common.enums.WinConditionType.REACH_END)
                                .createdAt(LocalDateTime.now())
                                .tiles(new ArrayList<>())
                                .build();

                testTiles = Arrays.asList(
                                GameTileDto.builder().position(0).actionType(TileActionType.DEFAULT).build(),
                                GameTileDto.builder().position(1).actionType(TileActionType.DEFAULT).build(),
                                GameTileDto.builder().position(2).actionType(TileActionType.DEFAULT).build(),
                                GameTileDto.builder().position(3).actionType(TileActionType.DEFAULT).build(),
                                GameTileDto.builder().position(4).actionType(TileActionType.DEFAULT).build());
        }

        @Test
        void createGame_ShouldCreateGame() {
                // Arrange
                CreateGameRequest request = CreateGameRequest.builder()
                                .gameName("Test Game")
                                .gameDescription("A test game")
                                .tiles(testTiles)
                                .deckType(DeckType.CUSTOM_DECK)
                                .diceType(com.bgs.board_game_api.common.enums.DiceType.D6)
                                .winConditionType(com.bgs.board_game_api.common.enums.WinConditionType.REACH_END)
                                .build();

                SecurityContextHolder.setContext(securityContext);
                when(securityContext.getAuthentication()).thenReturn(authentication);
                when(authentication.isAuthenticated()).thenReturn(true);
                when(authentication.getPrincipal()).thenReturn(userDetails);
                when(userDetails.getUsername()).thenReturn("test@example.com");
                when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
                when(deckRepository.findByDeckType(DeckType.CUSTOM_DECK)).thenReturn(Optional.of(testDeck));
                when(gameRepository.save(any(GameEntity.class))).thenReturn(testGame);

                // Act
                CreateGameResponse response = gameService.createGame(request);

                // Assert
                verify(gameCreationTileValidator).validateTiles(request.getTiles());
                assertEquals(1L, response.getGameId());
                assertEquals("Test Game", response.getGameName());
                assertEquals("A test game", response.getGameDescription());
                assertEquals("Custom Deck", response.getCardDeckName());
                assertEquals("testuser", response.getCreatorName());
                assertEquals("Game created successfully", response.getMessage());
        }

        @Test
        void createGame_WithNonExistentAuthenticatedUser_ShouldThrowException() {
                // Arrange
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

                // Act & Assert
                assertThrows(AuthenticatedUserNotFoundException.class, () -> gameService.createGame(request));
                verify(userRepository).findByEmail("nonexistent@example.com");
        }

        @Test
        void getGame_ShouldReturnGame() {
                // Arrange
                when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));

                // Act
                GameDto gameDto = gameService.getGame(1L);

                // Assert
                assertEquals(1L, gameDto.getGameId());
                assertEquals("Test Game", gameDto.getGameName());
        }

        @Test
        void getGame_WithInvalidId_ShouldThrowException() {
                // Arrange
                when(gameRepository.findById(999L)).thenReturn(Optional.empty());

                // Act & Assert
                assertThrows(GameNotFoundException.class, () -> gameService.getGame(999L));
        }

        @Test
        void getAllGames_ShouldReturnAllGames() {
                // Arrange
                UserEntity user2 = UserEntity.builder()
                                .id(2L)
                                .username("user2")
                                .email("user2@test.com")
                                .build();

                DeckEntity deck2 = DeckEntity.builder()
                                .id(2L)
                                .deckType(DeckType.CUSTOM_DECK)
                                .displayName("Another Deck")
                                .build();

                GameEntity game2 = GameEntity.builder()
                                .id(2L)
                                .gameName("Game 2")
                                .description("Another game")
                                .creator(user2)
                                .deck(deck2)
                                .diceType(com.bgs.board_game_api.common.enums.DiceType.D6)
                                .winConditionType(com.bgs.board_game_api.common.enums.WinConditionType.REACH_END)
                                .createdAt(LocalDateTime.now())
                                .tiles(new ArrayList<>())
                                .build();

                List<GameEntity> games = Arrays.asList(testGame, game2);
                when(gameRepository.findAll()).thenReturn(games);

                // Act
                GetAllGamesResponse response = gameService.getGames();

                // Assert
                assertEquals(2, response.getGames().size());
                assertEquals(2, response.getTotalCount());
                assertEquals("Test Game", response.getGames().get(0).getGameName());
                assertEquals("Game 2", response.getGames().get(1).getGameName());
        }

        @Test
        void updateGame_ShouldUpdateGame() {
                // Arrange
                long gameId = 1L;
                CreateGameRequest request = CreateGameRequest.builder()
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

                // Act
                gameService.updateGame(gameId, request);

                // Assert
                verify(gameCreationTileValidator).validateTiles(request.getTiles());
                verify(gameRepository).findById(1L);
                verify(gameRepository).save(any(GameEntity.class));
                verify(gameTileRepository).deleteAll(any());
        }

        @Test
        void updateGame_WithNonExistentGame_ShouldThrowException() {
                // Arrange
                long gameId = 999L;
                CreateGameRequest request = CreateGameRequest.builder()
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

                // Act & Assert
                assertThrows(GameNotFoundException.class, () -> gameService.updateGame(gameId, request));
        }

        @Test
        void updateGame_WithUnauthorizedUser_ShouldThrowForbiddenException() {
                // Arrange
                long gameId = 1L;
                CreateGameRequest request = CreateGameRequest.builder()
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

                // Act & Assert
                assertThrows(ForbiddenException.class, () -> gameService.updateGame(gameId, request));
        }

        @Test
        void deleteGame_ShouldDeleteGame() {
                // Arrange
                long gameId = 1L;

                SecurityContextHolder.setContext(securityContext);
                when(securityContext.getAuthentication()).thenReturn(authentication);
                when(authentication.isAuthenticated()).thenReturn(true);
                when(authentication.getPrincipal()).thenReturn(userDetails);
                when(userDetails.getUsername()).thenReturn("test@example.com");
                when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
                when(gameRepository.findById(gameId)).thenReturn(Optional.of(testGame));
                when(gameSessionRepository.findByGame_IdAndStatusIn(any(), any())).thenReturn(new ArrayList<>());

                // Act
                gameService.deleteGame(gameId);

                // Assert
                verify(gameRepository).deleteById(gameId);
        }

        @Test
        void deleteGame_WithUnauthorizedUser_ShouldThrowForbiddenException() {
                // Arrange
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

                // Act & Assert
                assertThrows(ForbiddenException.class, () -> gameService.deleteGame(gameId));
        }

        @Test
        void deleteGame_WithActiveSessions_ShouldThrowException() {
                // Arrange
                long gameId = 1L;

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
                                .thenReturn(Collections.singletonList(activeSession));

                // Act & Assert
                IllegalStateException exception = assertThrows(IllegalStateException.class,
                                () -> gameService.deleteGame(gameId));

                assertTrue(exception.getMessage().contains("Cannot delete game while active game sessions exist"));
        }

        @Test
        void updateGame_WithActiveSessions_ShouldThrowException() {
                // Arrange
                long gameId = 1L;
                CreateGameRequest request = CreateGameRequest.builder()
                                .gameName("Updated Game")
                                .gameDescription("Updated description")
                                .tiles(testTiles)
                                .build();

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
                                .thenReturn(Collections.singletonList(activeSession));

                // Act & Assert
                IllegalStateException exception = assertThrows(IllegalStateException.class,
                                () -> gameService.updateGame(gameId, request));

                assertTrue(exception.getMessage().contains("Cannot update game while active game sessions exist"));
        }

}
