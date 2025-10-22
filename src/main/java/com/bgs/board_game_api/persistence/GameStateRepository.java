package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GameStateRepository extends JpaRepository<GameStateEntity, Long> {
    // Find game state by session ID
    Optional<GameStateEntity> findBySession_Id(Long sessionId);

    // Check if game state exists for a session
    boolean existsBySession_Id(Long sessionId);
}

