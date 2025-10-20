package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.GameEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GameRepository extends JpaRepository<GameEntity, Long> {
    List<GameEntity> findByCreator_Id(Long creatorId);
}
