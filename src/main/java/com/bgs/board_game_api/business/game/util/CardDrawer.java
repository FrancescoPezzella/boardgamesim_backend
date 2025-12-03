package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.persistence.CardRepository;
import com.bgs.board_game_api.persistence.DrawnCardRepository;
import com.bgs.board_game_api.persistence.entity.CardEntity;
import com.bgs.board_game_api.persistence.entity.DeckEntity;
import com.bgs.board_game_api.persistence.entity.DrawnCardEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CardDrawer {

    private final CardRepository cardRepository;
    private final DrawnCardRepository drawnCardRepository;
    private static final ThreadLocal<SecureRandom> SECURE_RANDOM =
            ThreadLocal.withInitial(SecureRandom::new);

    public String drawRandomCard(GameSessionEntity session, DeckEntity deck) {
        SecureRandom random = SECURE_RANDOM.get();
        if (deck == null) {
            return null;
        }

        List<CardEntity> allCards = cardRepository.findByDeck(deck);
        if (allCards.isEmpty()) {
            return null;
        }

        // Get list of already drawn card IDs for this session
        List<Long> drawnCardIds = drawnCardRepository.findDrawnCardIdsBySessionId(session.getId());

        // Filter out already drawn cards
        List<CardEntity> availableCards = allCards.stream()
                .filter(card -> !drawnCardIds.contains(card.getId()))
                .toList();

        // If all cards are drawn, reset the deck for this session
        if (availableCards.isEmpty()) {
            drawnCardRepository.deleteBySession_Id(session.getId());
            availableCards = allCards;
        }

        // Draw a random card from available cards
        CardEntity drawnCard = availableCards.get(random.nextInt(availableCards.size()));

        // Mark card as drawn for this session
        DrawnCardEntity drawnCardRecord = DrawnCardEntity.builder()
                .session(session)
                .card(drawnCard)
                .build();
        drawnCardRepository.save(drawnCardRecord);

        return drawnCard.getCardText();
    }

}
