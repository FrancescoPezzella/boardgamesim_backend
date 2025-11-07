package com.bgs.board_game_api.mapper;

import com.bgs.board_game_api.dto.game.CreateGameResponse;
import com.bgs.board_game_api.dto.game.GameDto;
import com.bgs.board_game_api.dto.game.GameTileDto;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameTileEntity;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class GameMapper {

    private GameMapper() {
    }

    public static GameDto toDto(GameEntity entity) {
        List<GameTileDto> tiles = entity.getTiles() != null
                ? entity.getTiles().stream()
                        .map(GameMapper::toTileDto)
                        .collect(Collectors.toList())
                : List.of();

        return GameDto.builder()
                .gameId(entity.getId())
                .gameName(entity.getGameName())
                .gameDescription(entity.getDescription())
                .creatorName(entity.getCreator().getUsername())
                .diceTypeName(entity.getDiceType().getDisplayName())
                .cardDeckName(entity.getDeck().getDisplayName())
                .winConditionName(entity.getWinConditionType().getDisplayName())
                .tiles(tiles)
                .build();
    }

    public static GameTileDto toTileDto(GameTileEntity tileEntity) {
        return GameTileDto.builder()
                .position(tileEntity.getPosition())
                .actionType(tileEntity.getActionType())
                .actionValue(tileEntity.getActionValue())
                .build();
    }

    public static List<GameTileEntity> toTileEntities(GameEntity game, List<GameTileDto> tileDtos) {
        return tileDtos.stream()
                .sorted(Comparator.comparingInt(GameTileDto::getPosition))
                .map(tileDto -> GameTileEntity.builder()
                        .game(game)
                        .position(tileDto.getPosition())
                        .actionType(tileDto.getActionType())
                        .actionValue(tileDto.getActionValue())
                        .build())
                .collect(Collectors.toList());
    }

    public static CreateGameResponse toCreateResponse(GameEntity entity, String message) {
        List<GameTileDto> tiles = entity.getTiles() != null
                ? entity.getTiles().stream()
                .map(GameMapper::toTileDto)
                .collect(Collectors.toList())
                : List.of();

        return CreateGameResponse.builder()
                .gameId(entity.getId())
                .gameName(entity.getGameName())
                .gameDescription(entity.getDescription())
                .creatorName(entity.getCreator().getUsername())
                .diceTypeName(entity.getDiceType() != null ? entity.getDiceType().getDisplayName() : null)
                .cardDeckName(entity.getDeck() != null ? entity.getDeck().getDisplayName() : null)
                .winConditionName(entity.getWinConditionType() != null ? entity.getWinConditionType().getDisplayName() : null)
                .tiles(tiles)
                .createdAt(entity.getCreatedAt())
                .message(message)
                .build();
    }
}
