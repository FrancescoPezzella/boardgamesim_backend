package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.domain.gameDTO.GameData;
import com.bgs.board_game_api.domain.gameDTO.GameTileRequest;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameTileEntity;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

final class GameDataConverter {
        private GameDataConverter() {
        }

        public static GameData convert(GameEntity entity) {
                List<GameTileRequest> tiles = entity.getTiles() != null
                                ? entity.getTiles().stream()
                                                .map(GameDataConverter::convertTile)
                                                .collect(Collectors.toList())
                                : List.of();

                return GameData.builder()
                                .gameId(entity.getId())
                                .gameName(entity.getGameName())
                                .gameDescription(entity.getDescription())
                                .creatorId(entity.getCreator().getId())
                                .tiles(tiles)
                                .build();
        }

        public static GameTileRequest convertTile(GameTileEntity tileEntity) {
                return GameTileRequest.builder()
                                .position(tileEntity.getPosition())
                                .actionType(tileEntity.getActionType())
                                .actionValue(tileEntity.getActionValue())
                                .build();
        }

        public static List<GameTileEntity> createTileEntities(GameEntity game, List<GameTileRequest> tileDTOs) {
                return tileDTOs.stream()
                                .sorted(Comparator.comparingInt(GameTileRequest::getPosition))
                                .map(tileDTO -> GameTileEntity.builder()
                                                .game(game)
                                                .position(tileDTO.getPosition())
                                                .actionType(tileDTO.getActionType())
                                                .actionValue(tileDTO.getActionValue())
                                                .build())
                                .collect(Collectors.toList());
        }
}
