package com.bgs.board_game_api.business.util;

import com.bgs.board_game_api.common.enums.*;
import com.bgs.board_game_api.dto.util.MetadataDto;
import com.bgs.board_game_api.dto.util.MetadataListDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MetadataServiceImplTest {

    @InjectMocks
    private MetadataServiceImpl metadataService;

    @Test
    void getMetadata_ShouldReturnAllMetadataLists() {
        // Act
        List<MetadataListDto> result = metadataService.getMetadata();

        // Assert
        assertNotNull(result);
        assertEquals(6, result.size(), "Should return 6 metadata lists");
    }

    @Test
    void getMetadata_ShouldContainAllExpectedTypes() {
        // Act
        List<MetadataListDto> result = metadataService.getMetadata();

        // Assert
        List<String> types = result.stream()
                .map(MetadataListDto::getType)
                .toList();

        assertTrue(types.contains("TILE_ACTION_TYPE"), "Should contain TILE_ACTION_TYPE");
        assertTrue(types.contains("DICE_TYPE"), "Should contain DICE_TYPE");
        assertTrue(types.contains("DECK_TYPE"), "Should contain DECK_TYPE");
        assertTrue(types.contains("WIN_CONDITION_TYPE"), "Should contain WIN_CONDITION_TYPE");
        assertTrue(types.contains("GAME_PHASE"), "Should contain GAME_PHASE");
        assertTrue(types.contains("GAME_STATUS"), "Should contain GAME_STATUS");
    }

    @Test
    void getMetadata_ShouldContainAllTileActionTypes() {
        // Act
        List<MetadataListDto> result = metadataService.getMetadata();
        MetadataListDto tileActionMetadata = result.stream()
                .filter(m -> "TILE_ACTION_TYPE".equals(m.getType()))
                .findFirst()
                .orElseThrow();

        // Assert
        assertNotNull(tileActionMetadata.getMetadata());
        assertEquals(TileActionType.values().length, tileActionMetadata.getMetadata().size());

        // Verify specific tile action types
        Optional<MetadataDto> defaultAction = tileActionMetadata.getMetadata().stream()
                .filter(m -> "DEFAULT".equals(m.getParamKey()))
                .findFirst();
        assertTrue(defaultAction.isPresent());
        assertEquals("Default", defaultAction.get().getParamValue());
        assertEquals("No special effect", defaultAction.get().getDescription());
        assertEquals("bg-stone-400", defaultAction.get().getColor());
        assertEquals("CircleSlash", defaultAction.get().getIcon());
        assertFalse(defaultAction.get().getNeedsValue());

        Optional<MetadataDto> moveForward = tileActionMetadata.getMetadata().stream()
                .filter(m -> "MOVE_FORWARD".equals(m.getParamKey()))
                .findFirst();
        assertTrue(moveForward.isPresent());
        assertEquals("Move Forward", moveForward.get().getParamValue());
        assertEquals("Move forward specified number of spaces", moveForward.get().getDescription());
        assertEquals("bg-emerald-400", moveForward.get().getColor());
        assertEquals("ArrowRight", moveForward.get().getIcon());
        assertTrue(moveForward.get().getNeedsValue());
    }

    @Test
    void getMetadata_ShouldContainAllDiceTypes() {
        // Act
        List<MetadataListDto> result = metadataService.getMetadata();
        MetadataListDto diceMetadata = result.stream()
                .filter(m -> "DICE_TYPE".equals(m.getType()))
                .findFirst()
                .orElseThrow();

        // Assert
        assertNotNull(diceMetadata.getMetadata());
        assertEquals(DiceType.values().length, diceMetadata.getMetadata().size());

        // Verify specific dice type
        Optional<MetadataDto> d6 = diceMetadata.getMetadata().stream()
                .filter(m -> "D6".equals(m.getParamKey()))
                .findFirst();
        assertTrue(d6.isPresent());
        assertEquals("Standard 6-sided dice", d6.get().getDescription());
        assertEquals("bg-sky-400", d6.get().getColor());
        assertEquals("Dice6", d6.get().getIcon());
        assertFalse(d6.get().getNeedsValue());
    }

    @Test
    void getMetadata_ShouldContainAllDeckTypes() {
        // Act
        List<MetadataListDto> result = metadataService.getMetadata();
        MetadataListDto deckMetadata = result.stream()
                .filter(m -> "DECK_TYPE".equals(m.getType()))
                .findFirst()
                .orElseThrow();

        // Assert
        assertNotNull(deckMetadata.getMetadata());
        assertEquals(DeckType.values().length, deckMetadata.getMetadata().size());

        // Verify specific deck type
        Optional<MetadataDto> customDeck = deckMetadata.getMetadata().stream()
                .filter(m -> "CUSTOM_DECK".equals(m.getParamKey()))
                .findFirst();
        assertTrue(customDeck.isPresent());
        assertEquals("Custom deck with special cards", customDeck.get().getDescription());
        assertEquals("bg-violet-400", customDeck.get().getColor());
        assertFalse(customDeck.get().getNeedsValue());
    }

    @Test
    void getMetadata_ShouldContainAllWinConditionTypes() {
        // Act
        List<MetadataListDto> result = metadataService.getMetadata();
        MetadataListDto winConditionMetadata = result.stream()
                .filter(m -> "WIN_CONDITION_TYPE".equals(m.getType()))
                .findFirst()
                .orElseThrow();

        // Assert
        assertNotNull(winConditionMetadata.getMetadata());
        assertEquals(WinConditionType.values().length, winConditionMetadata.getMetadata().size());

        // Verify specific win condition type
        Optional<MetadataDto> reachEnd = winConditionMetadata.getMetadata().stream()
                .filter(m -> "REACH_END".equals(m.getParamKey()))
                .findFirst();
        assertTrue(reachEnd.isPresent());
        assertEquals("First player to reach the final tile wins", reachEnd.get().getDescription());
        assertEquals("bg-lime-400", reachEnd.get().getColor());
        assertEquals("Flag", reachEnd.get().getIcon());
        assertFalse(reachEnd.get().getNeedsValue());
    }

    @Test
    void getMetadata_ShouldContainAllGamePhases() {
        // Act
        List<MetadataListDto> result = metadataService.getMetadata();
        MetadataListDto gamePhaseMetadata = result.stream()
                .filter(m -> "GAME_PHASE".equals(m.getType()))
                .findFirst()
                .orElseThrow();

        // Assert
        assertNotNull(gamePhaseMetadata.getMetadata());
        assertEquals(GamePhase.values().length, gamePhaseMetadata.getMetadata().size());

        // Verify specific game phase
        Optional<MetadataDto> rolling = gamePhaseMetadata.getMetadata().stream()
                .filter(m -> "ROLLING".equals(m.getParamKey()))
                .findFirst();
        assertTrue(rolling.isPresent());
        assertEquals("Player is rolling dice", rolling.get().getDescription());
        assertEquals("bg-sky-400", rolling.get().getColor());
        assertFalse(rolling.get().getNeedsValue());
    }

    @Test
    void getMetadata_ShouldContainAllGameStatuses() {
        // Act
        List<MetadataListDto> result = metadataService.getMetadata();
        MetadataListDto gameStatusMetadata = result.stream()
                .filter(m -> "GAME_STATUS".equals(m.getType()))
                .findFirst()
                .orElseThrow();

        // Assert
        assertNotNull(gameStatusMetadata.getMetadata());
        assertEquals(GameStatus.values().length, gameStatusMetadata.getMetadata().size());

        // Verify specific game status
        Optional<MetadataDto> inProgress = gameStatusMetadata.getMetadata().stream()
                .filter(m -> "IN_PROGRESS".equals(m.getParamKey()))
                .findFirst();
        assertTrue(inProgress.isPresent());
        assertEquals("Game is on-going", inProgress.get().getDescription());
        assertEquals("bg-sky-400", inProgress.get().getColor());
        assertFalse(inProgress.get().getNeedsValue());
    }

    @Test
    void getMetadata_ShouldSetNeedsValueCorrectlyForTileActions() {
        // Act
        List<MetadataListDto> result = metadataService.getMetadata();
        MetadataListDto tileActionMetadata = result.stream()
                .filter(m -> "TILE_ACTION_TYPE".equals(m.getType()))
                .findFirst()
                .orElseThrow();

        // Assert
        Optional<MetadataDto> teleport = tileActionMetadata.getMetadata().stream()
                .filter(m -> "TELEPORT".equals(m.getParamKey()))
                .findFirst();
        assertTrue(teleport.isPresent());
        assertTrue(teleport.get().getNeedsValue(), "TELEPORT should need a value");

        Optional<MetadataDto> moveBack = tileActionMetadata.getMetadata().stream()
                .filter(m -> "MOVE_BACK".equals(m.getParamKey()))
                .findFirst();
        assertTrue(moveBack.isPresent());
        assertTrue(moveBack.get().getNeedsValue(), "MOVE_BACK should need a value");

        Optional<MetadataDto> drawCard = tileActionMetadata.getMetadata().stream()
                .filter(m -> "DRAW_CARD".equals(m.getParamKey()))
                .findFirst();
        assertTrue(drawCard.isPresent());
        assertFalse(drawCard.get().getNeedsValue(), "DRAW_CARD should not need a value");
    }

    @Test
    void getMetadata_ShouldHaveAllMetadataFieldsPopulated() {
        // Act
        List<MetadataListDto> result = metadataService.getMetadata();

        // Assert
        for (MetadataListDto metadataList : result) {
            assertNotNull(metadataList.getType(), "Type should not be null");
            assertNotNull(metadataList.getMetadata(), "Metadata list should not be null");

            for (MetadataDto metadata : metadataList.getMetadata()) {
                assertNotNull(metadata.getParamKey(), "ParamKey should not be null");
                assertNotNull(metadata.getParamValue(), "ParamValue should not be null");
                assertNotNull(metadata.getDescription(), "Description should not be null");
                assertNotNull(metadata.getColor(), "Color should not be null");
                assertNotNull(metadata.getIcon(), "Icon should not be null");
                assertNotNull(metadata.getNeedsValue(), "NeedsValue should not be null");
            }
        }
    }
}
