package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.GameEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GameDataRepository extends JpaRepository<GameEntity, Long> {
    List<GameEntity> findByCreatorId(Long creatorId);
}
