package com.bgs.board_game_api.business.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgs.board_game_api.business.game.util.GameplayMessageBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GameplayMessageBuilderTest {

    @InjectMocks
    private GameplayMessageBuilder gameplayMessageBuilder;

    @Test
    void buildPositionProgressionMessage_WithNullPositions_ShouldReturnMoved() {
        // Act
        String result = gameplayMessageBuilder.buildPositionProgressionMessage(null, null);

        // Assert
        assertEquals("Moved", result);
    }

    @Test
    void buildPositionProgressionMessage_WithEmptyPositions_ShouldReturnMoved() {
        // Act
        String result = gameplayMessageBuilder.buildPositionProgressionMessage(Collections.emptyList(), null);

        // Assert
        assertEquals("Moved", result);
    }

    @Test
    void buildPositionProgressionMessage_WithSinglePosition_ShouldReturnSimpleMessage() {
        // Arrange
        List<Integer> positions = List.of(5);

        // Act
        String result = gameplayMessageBuilder.buildPositionProgressionMessage(positions, null);

        // Assert
        assertEquals("Moved to Tile 5", result);
    }

    @Test
    void buildPositionProgressionMessage_WithSinglePositionAndCardMessage_ShouldIncludeCard() {
        // Arrange
        List<Integer> positions = List.of(5);
        String cardMessage = "drink water";

        // Act
        String result = gameplayMessageBuilder.buildPositionProgressionMessage(positions, cardMessage);

        // Assert
        assertEquals("Moved to Tile 5 - Card: drink water", result);
    }

    @Test
    void buildPositionProgressionMessage_WithMultiplePositions_ShouldBuildProgressionMessage() {
        // Arrange
        List<Integer> positions = Arrays.asList(0, 3, 7);

        // Act
        String result = gameplayMessageBuilder.buildPositionProgressionMessage(positions, null);

        // Assert
        assertEquals("Moved to Tile 0 > Moved to Tile 3 > Moved to Tile 7", result);
    }

    @Test
    void buildPositionProgressionMessage_WithMultiplePositionsAndCardMessage_ShouldIncludeCard() {
        // Arrange
        List<Integer> positions = Arrays.asList(0, 3, 7);
        String cardMessage = "eat a banana";

        // Act
        String result = gameplayMessageBuilder.buildPositionProgressionMessage(positions, cardMessage);

        // Assert
        assertEquals("Moved to Tile 0 > Moved to Tile 3 > Moved to Tile 7 - Card: eat a banana", result);
    }

    @Test
    void buildPositionProgressionMessage_WithTwoPositions_ShouldBuildProgressionMessage() {
        // Arrange
        List<Integer> positions = Arrays.asList(1, 4);

        // Act
        String result = gameplayMessageBuilder.buildPositionProgressionMessage(positions, null);

        // Assert
        assertEquals("Moved to Tile 1 > Moved to Tile 4", result);
    }

    @Test
    void buildPositionProgressionMessage_WithEmptyCardMessage_ShouldNotIncludeCard() {
        // Arrange
        List<Integer> positions = List.of(5);
        String cardMessage = "";

        // Act
        String result = gameplayMessageBuilder.buildPositionProgressionMessage(positions, cardMessage);

        // Assert
        assertEquals("Moved to Tile 5", result);
    }

    @Test
    void buildPositionProgressionMessage_WithNullCardMessage_ShouldNotIncludeCard() {
        // Arrange
        List<Integer> positions = Arrays.asList(5, 8);

        // Act
        String result = gameplayMessageBuilder.buildPositionProgressionMessage(positions, null);

        // Assert
        assertEquals("Moved to Tile 5 > Moved to Tile 8", result);
    }

    @Test
    void buildPositionProgressionMessage_WithLongProgression_ShouldBuildCorrectMessage() {
        // Arrange
        List<Integer> positions = Arrays.asList(0, 2, 5, 8, 10, 12);

        // Act
        String result = gameplayMessageBuilder.buildPositionProgressionMessage(positions, null);

        // Assert
        assertEquals("Moved to Tile 0 > Moved to Tile 2 > Moved to Tile 5 > Moved to Tile 8 > Moved to Tile 10 > Moved to Tile 12", result);
    }

    @Test
    void buildPositionProgressionMessage_WithMutableList_ShouldWorkCorrectly() {
        // Arrange
        List<Integer> positions = new ArrayList<>();
        positions.add(0);
        positions.add(3);

        // Act
        String result = gameplayMessageBuilder.buildPositionProgressionMessage(positions, null);

        // Assert
        assertEquals("Moved to Tile 0 > Moved to Tile 3", result);
    }
}
