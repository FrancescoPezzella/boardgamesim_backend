package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameStateRepository extends JpaRepository<GameStateEntity, Long> {

    // No custom repository methods needed so far...

}
