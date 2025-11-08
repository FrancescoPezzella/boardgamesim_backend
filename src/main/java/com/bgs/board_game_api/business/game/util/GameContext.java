package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;

public record GameContext(
        GameSessionEntity session,
        GameStateEntity gameState) {
}
