package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.GameTileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GameTileRepository extends JpaRepository<GameTileEntity, Long> {

    List<GameTileEntity> findByGameIdOrderByPosition(Long gameId);

    void deleteByGameId(Long gameId);

    Optional<GameTileEntity> findByGame_IdAndPosition(Long gameId, Integer position);

}

