package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.persistence.GameSessionPlayerRepository;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TurnAdvancer {

    private final GameSessionPlayerRepository playerRepository;

    public void advanceTurn(GameSessionEntity session, GameStateEntity gameState) {
        List<GameSessionPlayerEntity> players = playerRepository
                .findBySession_IdOrderByPlayerOrderAsc(session.getId());

        if (players.isEmpty()) {
            throw new IllegalStateException("No players in session");
        }

        // Find current player's order
        Integer currentOrder = gameState.getCurrentTurnPlayer().getPlayerOrder();

        // Find next player in sequence (wrap around)
        GameSessionPlayerEntity nextPlayer = null;
        for (GameSessionPlayerEntity player : players) {
            if (player.getPlayerOrder() > currentOrder) {
                nextPlayer = player;
                break;
            }
        }

        // If no player with higher order, wrap to first player
        if (nextPlayer == null) {
            nextPlayer = players.getFirst();
        }

        // Update game state
        gameState.setCurrentTurnPlayer(nextPlayer);
        gameState.setCurrentTurnNumber(gameState.getCurrentTurnNumber() + 1);
        gameState.setGamePhase(GamePhase.ROLLING);
        gameState.setCurrentDiceRoll(null);
        gameState.setPendingActionValue(null);
    }

}
