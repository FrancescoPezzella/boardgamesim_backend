package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.CardEntity;
import com.bgs.board_game_api.persistence.entity.DeckEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CardRepository extends JpaRepository<CardEntity, Long> {

    List<CardEntity> findByDeck(DeckEntity deck);

}
