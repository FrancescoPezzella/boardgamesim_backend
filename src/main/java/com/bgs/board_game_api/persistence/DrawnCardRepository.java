package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.DrawnCardEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DrawnCardRepository extends JpaRepository<DrawnCardEntity, Long> {

    List<DrawnCardEntity> findBySession_Id(Long sessionId);

    @Query("SELECT dc.card.id FROM DrawnCardEntity dc WHERE dc.session.id = :sessionId")
    List<Long> findDrawnCardIdsBySessionId(@Param("sessionId") Long sessionId);

    void deleteBySession_Id(Long sessionId);

}


