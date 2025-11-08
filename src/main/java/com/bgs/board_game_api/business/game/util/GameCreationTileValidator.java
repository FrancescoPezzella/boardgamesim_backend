package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.dto.game.GameTileDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GameCreationTileValidator {

    // Validates tile positions and teleport targets
    public void validateTiles(List<GameTileDto> tiles) {
        if (tiles == null || tiles.isEmpty()) {
            throw new IllegalArgumentException("Game must have at least one tile");
        }

        int totalTiles = tiles.size();

        // Validate positions are sequential starting from 0
        // Sort tiles by position first, then validate
        List<GameTileDto> sortedTiles = tiles.stream()
                .sorted(Comparator.comparingInt(GameTileDto::getPosition))
                .toList();

        for (int i = 0; i < totalTiles; i++) {
            GameTileDto tile = sortedTiles.get(i);
            if (tile.getPosition() == null || tile.getPosition() != i) {
                throw new IllegalArgumentException("Tile positions must be sequential starting from 0");
            }
        }

        // Validate that MoveForward/MoveBackwards/Teleport don't cause turns that are too long or endless.
        validateNoNearEndlessTurn(tiles, totalTiles);

        // Validate teleport targets
        for (GameTileDto tile : tiles) {
            if (tile.getActionType() == TileActionType.TELEPORT) {
                if (tile.getActionValue() == null || tile.getActionValue() < 0 || tile.getActionValue() >= totalTiles) {
                    throw new IllegalArgumentException(
                            "Teleport target must be a valid tile position (0 to " + (totalTiles - 1) + ")");
                } else if (tile.getActionValue().equals(tile.getPosition())) {
                    throw new IllegalArgumentException(
                            "Teleport target can't be itself");
                }
            }
        }
    }

    private void validateNoNearEndlessTurn(List<GameTileDto> tiles, int totalTiles) {
        // Create an array for quick tile lookup by position
        GameTileDto[] tileArray = new GameTileDto[totalTiles];
        for (GameTileDto tile : tiles) {
            tileArray[tile.getPosition()] = tile;
        }

        // Check each tile for chains of 3+ consecutive movement tiles
        for (int i = 0; i < totalTiles; i++) {
            if (isMovementTile(tileArray[i])) {
                int chainLength = checkMovementChain(i, tileArray, totalTiles);
                if (chainLength >= 3) {
                    throw new IllegalArgumentException(
                            "Current configuration would cause a turn to last for " + chainLength +
                                    " moves or longer. Please change the tile setup."
                    );
                }
            }
        }
    }

    private boolean isMovementTile(GameTileDto tile) {
        return tile.getActionType() == TileActionType.MOVE_FORWARD ||
                tile.getActionType() == TileActionType.MOVE_BACK ||
                tile.getActionType() == TileActionType.TELEPORT;
    }

    private int checkMovementChain(int startPosition, GameTileDto[] tileArray, int totalTiles) {
        int chainLength = 1; // Start with the current tile
        int currentPosition = startPosition;

        // Follow the chain until we hit a non-movement tile or reach max
        while (chainLength < 4) {
            // Calculate next position based on current tile
            int nextPosition = calculateNextPosition(tileArray[currentPosition], currentPosition, totalTiles);

            // If next position is the same, out of bounds, or not a movement tile, break
            if (nextPosition == currentPosition ||
                    nextPosition < 0 ||
                    nextPosition >= totalTiles ||
                    !isMovementTile(tileArray[nextPosition])) {
                break;
            }

            chainLength++;
            currentPosition = nextPosition;

            // Safety check to prevent infinite loops in validation
            if (chainLength > totalTiles) break;
        }

        return chainLength;
    }

    private int calculateNextPosition(GameTileDto tile, int currentPosition, int totalTiles) {
        return switch (tile.getActionType()) {
            case MOVE_FORWARD -> {
                int spaces = tile.getActionValue() != null ? tile.getActionValue() : 1;
                yield Math.min(currentPosition + spaces, totalTiles - 1);
            }
            case MOVE_BACK -> {
                int spaces = tile.getActionValue() != null ? tile.getActionValue() : 1;
                yield Math.max(currentPosition - spaces, 0);
            }
            case TELEPORT -> tile.getActionValue() != null ? tile.getActionValue() : currentPosition;
            default -> currentPosition;
        };
    }
}
