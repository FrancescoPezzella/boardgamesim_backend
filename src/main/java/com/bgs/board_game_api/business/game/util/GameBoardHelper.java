package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.entity.GameTileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GameBoardHelper {

    private final GameTileRepository tileRepository;

    public int getLastTilePosition(Long gameId) {
        List<GameTileEntity> tiles = tileRepository.findByGameIdOrderByPosition(gameId);
        if (tiles.isEmpty()) {
            throw new IllegalStateException("Game has no tiles");
        }
        return tiles.size() - 1; // Last tile index (0-based)
    }

}

