package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import com.bgs.board_game_api.persistence.entity.GameTileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TileActionHandler {

    private final GameTileRepository tileRepository;
    private final TurnAdvancer turnAdvancer;

    public void checkAndHandleTileAction(GameSessionEntity session, GameStateEntity gameState, int position) {
        // Check if game is finished
        if (session.getStatus() == GameStatus.FINISHED) {
            gameState.setGamePhase(GamePhase.ROLLING); // Won't matter, but set it
            return;
        }

        Optional<GameTileEntity> tileOpt = tileRepository.findByGame_IdAndPosition(
                session.getGame().getId(), position);

        if (tileOpt.isPresent()) {
            GameTileEntity tile = tileOpt.get();

            // If tile has action, set phase to ACTION_RESOLVING
            if (tile.getActionType() != TileActionType.DEFAULT) {
                gameState.setGamePhase(GamePhase.ACTION_RESOLVING);
                gameState.setPendingActionValue(tile.getActionValue());
            } else {
                // No action, advance turn
                turnAdvancer.advanceTurn(session, gameState);
            }
        } else {
            // No tile found, advance turn
            turnAdvancer.advanceTurn(session, gameState);
        }
    }

}

