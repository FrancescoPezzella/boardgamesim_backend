package com.bgs.board_game_api.business;

import com.bgs.board_game_api.business.game.GameServiceImpl;
import com.bgs.board_game_api.domain.gameDTO.*;
import com.bgs.board_game_api.exception.GameNotFoundException;
import com.bgs.board_game_api.persistence.GameDataRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameServiceImplTest {

    @Mock
    private GameDataRepository gameDataRepository;

    @InjectMocks
    private GameServiceImpl gameService;

    private GameEntity testGame;

    @BeforeEach
    void setUp() {
        testGame = GameEntity.builder()
                .id(1L)
                .gameName("Test Game")
                .description("A test game")
                .creatorId(1L)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createGame_ShouldCreateGame() {
        // Given
        CreateGameRequest request = CreateGameRequest.builder()
                .gameName("Test Game")
                .gameDescription("A test game")
                .creatorId(1L)
                .build();

        when(gameDataRepository.save(any(GameEntity.class))).thenReturn(testGame);

        // When
        CreateGameResponse response = gameService.createGame(request);

        // Then
        assertEquals(1L, response.getGameId());
        assertEquals("Test Game", response.getGameName());
        verify(gameDataRepository).save(any(GameEntity.class));
    }

    @Test
    void getGame_ShouldReturnGame() {
        // Given
        when(gameDataRepository.findById(1L)).thenReturn(Optional.of(testGame));

        // When
        GameData gameData = gameService.getGame(1L);

        // Then
        assertEquals(1L, gameData.getGameId());
        assertEquals("Test Game", gameData.getGameName());
    }

    @Test
    void getGame_WithInvalidId_ShouldThrowException() {
        // Given
        when(gameDataRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(GameNotFoundException.class, () -> gameService.getGame(999L));
    }

    @Test
    void getAllGames_ShouldReturnAllGames() {
        // Given
        GameEntity game2 = GameEntity.builder()
                .id(2L)
                .gameName("Game 2")
                .description("Another game")
                .creatorId(2L)
                .createdAt(LocalDateTime.now())
                .build();

        List<GameEntity> games = Arrays.asList(testGame, game2);
        when(gameDataRepository.findAll()).thenReturn(games);

        GetAllGamesRequest request = GetAllGamesRequest.builder().build();

        // When
        GetAllGamesResponse response = gameService.getGames(request);

        // Then
        assertEquals(2, response.getGames().size());
        assertEquals("Test Game", response.getGames().get(0).getGameName());
        assertEquals("Game 2", response.getGames().get(1).getGameName());
    }
}

