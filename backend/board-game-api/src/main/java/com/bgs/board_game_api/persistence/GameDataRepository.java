package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.GameEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GameDataRepository {
    Optional<GameEntity> findById(Long id);
    List<GameEntity> findAll();
    GameEntity save(GameEntity game);
    void deleteById(Long id);
    long count();
    boolean existsById(Long id);
}
