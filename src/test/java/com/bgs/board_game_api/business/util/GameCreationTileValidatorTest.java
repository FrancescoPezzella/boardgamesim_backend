package com.bgs.board_game_api.business.util;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgs.board_game_api.business.game.util.GameCreationTileValidator;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.dto.game.GameTileDto;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GameCreationTileValidatorTest {

    @InjectMocks
    private GameCreationTileValidator validator;

    @BeforeEach
    void setUp() {
        // No shared setup required currently
    }

    @Test
    void validateTiles_WhenEmpty_ShouldThrow() {
        // Arrange
        List<GameTileDto> emptyTiles = List.of();
        
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validateTiles(emptyTiles));
        assertEquals("Game must have at least one tile", ex.getMessage());
    }

    @Test
    void validateTiles_WhenPositionsNotSequential_ShouldThrow() {
        // Arrange
        List<GameTileDto> tiles = List.of(
                GameTileDto.builder().position(0).actionType(TileActionType.DEFAULT).build(),
                GameTileDto.builder().position(2).actionType(TileActionType.DEFAULT).build());

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validateTiles(tiles));
        assertEquals("Tile positions must be sequential starting from 0", ex.getMessage());
    }

    @Test
    void validateTiles_WhenTeleportTargetOutOfBounds_ShouldThrow() {
        // Arrange
        List<GameTileDto> tiles = List.of(
                GameTileDto.builder().position(0).actionType(TileActionType.TELEPORT).actionValue(5).build(),
                GameTileDto.builder().position(1).actionType(TileActionType.DEFAULT).build(),
                GameTileDto.builder().position(2).actionType(TileActionType.DEFAULT).build(),
                GameTileDto.builder().position(3).actionType(TileActionType.DEFAULT).build(),
                GameTileDto.builder().position(4).actionType(TileActionType.DEFAULT).build());

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validateTiles(tiles));
        assertTrue(ex.getMessage().startsWith("Teleport target must be a valid tile position"));
    }

    @Test
    void validateTiles_WhenTeleportToSelf_ShouldThrow() {
        // Arrange
        List<GameTileDto> tiles = List.of(
                GameTileDto.builder().position(0).actionType(TileActionType.TELEPORT).actionValue(0).build(),
                GameTileDto.builder().position(1).actionType(TileActionType.DEFAULT).build(),
                GameTileDto.builder().position(2).actionType(TileActionType.DEFAULT).build());

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validateTiles(tiles));
        assertEquals("Teleport target can't be itself", ex.getMessage());
    }

    @Test
    void validateTiles_WhenMovementChainLengthIsTwo_ShouldPass() {
        // Arrange - Create a short chain: 0 -> 1 -> 2 (but break at 2 because DEFAULT)
        List<GameTileDto> tiles = List.of(
                GameTileDto.builder().position(0).actionType(TileActionType.TELEPORT).actionValue(1).build(),
                GameTileDto.builder().position(1).actionType(TileActionType.TELEPORT).actionValue(2).build(),
                GameTileDto.builder().position(2).actionType(TileActionType.DEFAULT).build(),
                GameTileDto.builder().position(3).actionType(TileActionType.DEFAULT).build());

        // Act & Assert
        assertDoesNotThrow(() -> validator.validateTiles(tiles));
    }

    @Test
    void validateTiles_WhenMovementChainLengthIsThreeOrMore_ShouldThrow() {
        // Arrange - Create a chain 0 -> 1 -> 2 -> 3 (three+ movement steps)
        List<GameTileDto> tiles = List.of(
                GameTileDto.builder().position(0).actionType(TileActionType.TELEPORT).actionValue(1).build(),
                GameTileDto.builder().position(1).actionType(TileActionType.TELEPORT).actionValue(2).build(),
                GameTileDto.builder().position(2).actionType(TileActionType.TELEPORT).actionValue(3).build(),
                GameTileDto.builder().position(3).actionType(TileActionType.DEFAULT).build(),
                GameTileDto.builder().position(4).actionType(TileActionType.DEFAULT).build());

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validateTiles(tiles));
        assertTrue(ex.getMessage().contains("would cause a turn to last for"));
    }

}
