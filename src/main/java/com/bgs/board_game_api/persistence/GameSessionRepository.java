package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GameSessionRepository extends JpaRepository<GameSessionEntity, Long> {
    // Find all sessions for a specific game
    List<GameSessionEntity> findByGame_Id(Long gameId);

    // Find all sessions hosted by a specific user
    List<GameSessionEntity> findByHost_Id(Long hostId);

    // Find all sessions by status
    List<GameSessionEntity> findByStatus(GameStatus status);

    // Find available sessions (not started) for a specific game
    List<GameSessionEntity> findByGame_IdAndStatus(Long gameId, GameStatus status);

    // Find active sessions for a specific game (NOT_STARTED or IN_PROGRESS)
    List<GameSessionEntity> findByGame_IdAndStatusIn(Long gameId, List<GameStatus> statuses);
}
