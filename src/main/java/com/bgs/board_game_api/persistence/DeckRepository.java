package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.common.enums.DeckType;
import com.bgs.board_game_api.persistence.entity.DeckEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DeckRepository extends JpaRepository<DeckEntity, Long> {

    Optional<DeckEntity> findByDeckType(DeckType deckType);

}

