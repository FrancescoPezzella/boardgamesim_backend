package com.bgs.board_game_api.business.util;

import com.bgs.board_game_api.common.enums.*;
import com.bgs.board_game_api.dto.util.MetadataDto;
import com.bgs.board_game_api.dto.util.MetadataListDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SuppressWarnings({"SwitchStatementWithTooFewBranches", "UnnecessaryDefault"})
@RequiredArgsConstructor
@Service
public class MetadataServiceImpl implements MetadataService {

    private static final String TILE_ACTION_TYPE = "TILE_ACTION_TYPE";
    private static final String DICE_TYPE = "DICE_TYPE";
    private static final String DECK_TYPE = "DECK_TYPE";
    private static final String WIN_CONDITION_TYPE = "WIN_CONDITION_TYPE";
    private static final String GAME_PHASE = "GAME_PHASE";
    private static final String GAME_STATUS = "GAME_STATUS";

    @Override
    public List<MetadataListDto> getMetadata() {
        List<MetadataListDto> metadataList = new ArrayList<>();
        // Game board enums
        metadataList.add(createMetadataListDto(TILE_ACTION_TYPE, TileActionType.values()));
        metadataList.add(createMetadataListDto(DICE_TYPE, DiceType.values()));
        metadataList.add(createMetadataListDto(DECK_TYPE, DeckType.values()));
        metadataList.add(createMetadataListDto(WIN_CONDITION_TYPE, WinConditionType.values()));
        // Game session/state enums
        metadataList.add(createMetadataListDto(GAME_PHASE, GamePhase.values()));
        metadataList.add(createMetadataListDto(GAME_STATUS, GameStatus.values()));
        return metadataList;
    }

    private MetadataListDto createMetadataListDto(String type, Enum<?>[] values) {
        List<MetadataDto> metadata = Arrays.stream(values)
                .map(value -> createMetadataDto(type, value))
                .toList();
        return new MetadataListDto(type, metadata);
    }

    private MetadataDto createMetadataDto(String type, Enum<?> value) {
        String displayName = formatEnumValue(value);
        return new MetadataDto(
                value.name(),
                displayName,
                getDescription(type, value),
                getColor(type, value),
                getIcon(type, value),
                getNeedsValue(type, value)
        );
    }

    private String formatEnumValue(Enum<?> value) {
        if (value instanceof DisplayableEnum) {
            return ((DisplayableEnum) value).getDisplayName();
        }
        return value.name();
    }

    // Description helpers
    private String getDescription(String type, Enum<?> value) {
        return switch (type) {
            case TILE_ACTION_TYPE -> getTileActionDescription((TileActionType) value);
            case DICE_TYPE -> getDiceDescription((DiceType) value);
            case DECK_TYPE -> getDeckDescription((DeckType) value);
            case WIN_CONDITION_TYPE -> getWinConditionDescription((WinConditionType) value);
            case GAME_PHASE -> getGamePhaseDescription((GamePhase) value);
            case GAME_STATUS -> getGameStatusDescription((GameStatus) value);
            default -> "No description added...";
        };
    }

    private String getTileActionDescription(TileActionType tileActionType) {
        return switch (tileActionType) {
            case DEFAULT -> "No special effect";
            case MOVE_FORWARD -> "Move forward specified number of spaces";
            case MOVE_BACK -> "Move backward specified number of spaces";
            case DRAW_CARD -> "Draw a card from the deck";
            case ROLL_AGAIN -> "Get an extra dice roll";
            case TELEPORT -> "Teleport to another tile position";
            default -> "No description added...";
        };
    }

    private String getDiceDescription(DiceType diceType) {
        return switch (diceType) {
            case D6 -> "Standard 6-sided dice";
            case D3 -> "Mario Party cursed 3-sided dice";
            case D20 -> "D&D 20-sided dice";
            default -> "No description added...";
        };
    }

    private String getDeckDescription(DeckType deckType) {
        return switch (deckType) {
            case CUSTOM_DECK -> "Custom deck with special cards";
            case MONOPOLY_DECK -> "Monopoly deck with monopoly cards";
            case GAME_OF_LIFE_DECK -> "A deck based on cards from the Game of Life";
            default -> "No description added...";
        };
    }

    private String getWinConditionDescription(WinConditionType winConditionType) {
        return switch (winConditionType) {
            case REACH_END ->  "First player to reach the final tile wins";
            //case MOST_POINTS -> "First player to get X amount of points wins";
            default -> "No description added...";
        };
    }

    private String getGamePhaseDescription(GamePhase phase) {
        return switch (phase) {
            case ROLLING -> "Player is rolling dice";
            case MOVING -> "Player is moving";
            default -> "No description added...";
        };
    }

    private String getGameStatusDescription(GameStatus status) {
        return switch (status) {
            case NOT_STARTED -> "Game hasn't started";
            case IN_PROGRESS -> "Game is on-going";
            case FINISHED -> "Game has finished";
            default -> "No description added...";
        };
    }

    // Color helper
    private String getColor(String type, Enum<?> value) {
        return switch (type) {
            case TILE_ACTION_TYPE -> getTileActionColor((TileActionType) value);
            case DICE_TYPE -> getDiceColor((DiceType) value);
            case DECK_TYPE -> getDeckColor((DeckType) value);
            case WIN_CONDITION_TYPE -> getWinConditionColor((WinConditionType) value);
            case GAME_PHASE -> getGamePhaseColor((GamePhase) value);
            case GAME_STATUS -> getGameStatusColor((GameStatus) value);
            default -> "bg-stone-500";
        };
    }

    private String getTileActionColor(TileActionType tileActionType) {
        return switch (tileActionType) {
            case DEFAULT -> "bg-stone-400";
            case MOVE_FORWARD -> "bg-emerald-400";
            case MOVE_BACK -> "bg-red-400";
            case DRAW_CARD -> "bg-sky-400";
            case ROLL_AGAIN -> "bg-violet-400";
            case TELEPORT -> "bg-indigo-400";
            default -> "bg-stone-500";
        };
    }

    private String getDiceColor(DiceType diceType) {
        return switch (diceType) {
            case D6 -> "bg-sky-400";
            case D3 -> "bg-indigo-400";
            case D20 -> "bg-fuchsia-400";
            default -> "bg-stone-500";
        };
    }

    private String getDeckColor(DeckType deckType) {
        return switch (deckType) {
            case CUSTOM_DECK -> "bg-violet-400";
            case MONOPOLY_DECK -> "bg-amber-400";
            case GAME_OF_LIFE_DECK ->  "bg-indigo-400";
            default -> "bg-stone-500";
        };
    }

    private String getWinConditionColor(WinConditionType winConditionType) {
        return switch (winConditionType) {
            case REACH_END -> "bg-lime-400";
            default -> "bg-stone-500";
        };
    }

    private String getGamePhaseColor(GamePhase phase) {
        return switch (phase) {
            case ROLLING -> "bg-sky-400";
            case MOVING -> "bg-lime-400";
            default -> "bg-stone-500";
        };
    }

    private String getGameStatusColor(GameStatus status) {
        return switch (status) {
            case NOT_STARTED -> "bg-stone-400";
            case IN_PROGRESS -> "bg-sky-400";
            case FINISHED -> "bg-lime-400";
            default -> "bg-stone-500";
        };
    }

    // Icon helper
    private String getIcon(String type, Enum<?> value) {
        return switch (type) {
            case TILE_ACTION_TYPE -> getTileActionIcon((TileActionType) value);
            case DICE_TYPE -> getDiceIcon((DiceType) value);
            case DECK_TYPE -> getDeckIcon((DeckType) value);
            case WIN_CONDITION_TYPE -> getWinConditionIcon((WinConditionType) value);
            default -> "Egg";
        };
    }

    private String getTileActionIcon(TileActionType tileActionType) {
        return switch (tileActionType) {
            case DEFAULT -> "CircleSlash";
            case MOVE_FORWARD -> "ArrowRight";
            case MOVE_BACK -> "ArrowLeft";
            case DRAW_CARD -> "Shuffle";
            case ROLL_AGAIN -> "Shell";
            case TELEPORT -> "Scan";
            default -> "Egg";
        };
    }

    private String getDiceIcon(DiceType diceType) {
        return switch (diceType) {
            case D6 -> "Dice6";
            case D3 -> "Dice3";
            case D20 -> "Dices";
            default -> "Egg";
        };
    }

    private String getDeckIcon(DeckType deckType) {
        return switch (deckType) {
            case CUSTOM_DECK -> "Receipt";
            case MONOPOLY_DECK -> "ReceiptEuro";
            case GAME_OF_LIFE_DECK -> "ReceiptText";
            default -> "Egg";
        };
    }

    private String getWinConditionIcon(WinConditionType winConditionType) {
        return switch (winConditionType) {
            case REACH_END -> "Flag";
            default -> "Egg";
        };
    }

    // Needs value helpers
    private Boolean getNeedsValue(String type, Enum<?> value) {
        if (TILE_ACTION_TYPE.equals(type)) {
            return getTileActionNeedsValue((TileActionType) value);
        }
        return false;
    }

    private Boolean getTileActionNeedsValue(TileActionType tileActionType) {
        return switch (tileActionType) {
            case MOVE_FORWARD, MOVE_BACK, TELEPORT -> true;
            default -> false;
        };
    }
}
