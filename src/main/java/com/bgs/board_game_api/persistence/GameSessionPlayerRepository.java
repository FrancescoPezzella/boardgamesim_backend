package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GameSessionPlayerRepository extends JpaRepository<GameSessionPlayerEntity, Long> {

    // Find all players in a specific session
    List<GameSessionPlayerEntity> findBySession_Id(Long sessionId);

    // Find all sessions a user is playing in
    List<GameSessionPlayerEntity> findByUser_Id(Long userId);

    // Find a specific player in a session
    Optional<GameSessionPlayerEntity> findBySession_IdAndUser_Id(Long sessionId, Long userId);

    // Check if user is already in a session
    boolean existsBySession_IdAndUser_Id(Long sessionId, Long userId);

    // Count players in a session
    long countBySession_Id(Long sessionId);

    // Find players ordered by their player_order
    List<GameSessionPlayerEntity> findBySession_IdOrderByPlayerOrderAsc(Long sessionId);

}
