package com.bgs.board_game_api.mapper;

import com.bgs.board_game_api.dto.gameplay.GameStateDto;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;

public final class GameStateMapper {

    private GameStateMapper() {
    }

    public static GameStateDto toDto(GameStateEntity entity) {
        return GameStateDto.builder()
                .sessionId(entity.getSession().getId())
                .currentTurnPlayerId(entity.getCurrentTurnPlayer().getId())
                .currentTurnPlayerUsername(entity.getCurrentTurnPlayer().getUser().getUsername())
                .currentTurnNumber(entity.getCurrentTurnNumber())
                .gamePhase(entity.getGamePhase())
                .currentDiceRoll(entity.getCurrentDiceRoll())
                .pendingActionValue(entity.getPendingActionValue())
                .build();
    }

}

