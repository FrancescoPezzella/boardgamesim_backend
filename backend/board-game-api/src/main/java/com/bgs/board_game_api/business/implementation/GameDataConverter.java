package com.bgs.board_game_api.business.implementation;

import com.bgs.board_game_api.domain.GameData;
import com.bgs.board_game_api.persistence.entity.GameEntity;

final class GameDataConverter {
    private GameDataConverter() {

    }

    public static GameData convert(GameEntity entity) {
        return GameData.builder()
                .gameId(entity.getId())
                .gameName(entity.getGameName())
                .gameDescription(entity.getDescription())
                .creator(entity.getCreator())
                .build();
    }
}
