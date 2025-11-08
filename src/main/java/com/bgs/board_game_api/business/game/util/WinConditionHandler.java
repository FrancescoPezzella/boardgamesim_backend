package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class WinConditionHandler {

    private final GameSessionRepository sessionRepository;

    public boolean checkAndHandleWinCondition(GameSessionEntity session, GameSessionPlayerEntity player,
            int position, int lastTilePosition) {
        if (position >= lastTilePosition) {
            session.setStatus(GameStatus.FINISHED);
            session.setWinner(player.getUser());
            session.setEndedAt(LocalDateTime.now());
            sessionRepository.save(session);
            return true;
        }
        return false;
    }

}
