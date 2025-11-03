package com.bgs.board_game_api.business.util;

import com.bgs.board_game_api.business.game.util.GameBoardHelper;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameTileEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameBoardHelperTest {

    @Mock
    private GameTileRepository tileRepository;

    @InjectMocks
    private GameBoardHelper gameBoardHelper;

    private List<GameTileEntity> testTiles;

    @BeforeEach
    void setUp() {
        GameEntity testGame = GameEntity.builder()
                .id(1L)
                .gameName("Test Game")
                .build();

        testTiles = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            testTiles.add(GameTileEntity.builder()
                    .id((long) (i + 1))
                    .game(testGame)
                    .position(i)
                    .build());
        }
    }

    @Test
    void getLastTilePosition_ShouldReturnLastTileIndex() {
        // Given
        when(tileRepository.findByGameIdOrderByPosition(1L)).thenReturn(testTiles);

        // When
        int lastPosition = gameBoardHelper.getLastTilePosition(1L);

        // Then
        assertEquals(9, lastPosition); // Last tile index is 9 (0-based)
        verify(tileRepository).findByGameIdOrderByPosition(1L);
    }

}

