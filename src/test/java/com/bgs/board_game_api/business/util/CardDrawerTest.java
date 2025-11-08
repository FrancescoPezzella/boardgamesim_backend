package com.bgs.board_game_api.business.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgs.board_game_api.business.game.util.CardDrawer;
import com.bgs.board_game_api.common.enums.DeckType;
import com.bgs.board_game_api.persistence.CardRepository;
import com.bgs.board_game_api.persistence.DrawnCardRepository;
import com.bgs.board_game_api.persistence.entity.CardEntity;
import com.bgs.board_game_api.persistence.entity.DeckEntity;
import com.bgs.board_game_api.persistence.entity.DrawnCardEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardDrawerTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private DrawnCardRepository drawnCardRepository;

    @InjectMocks
    private CardDrawer cardDrawer;

    private GameSessionEntity testSession;
    private DeckEntity testDeck;
    private List<CardEntity> testCards;

    @BeforeEach
    void setUp() {
        testSession = GameSessionEntity.builder()
                .id(1L)
                .build();

        testDeck = DeckEntity.builder()
                .id(1L)
                .deckType(DeckType.CUSTOM_DECK)
                .displayName("Custom Deck")
                .build();

        testCards = Arrays.asList(
                CardEntity.builder().id(1L).deck(testDeck).cardText("drink water").build(),
                CardEntity.builder().id(2L).deck(testDeck).cardText("eat a banana").build(),
                CardEntity.builder().id(3L).deck(testDeck).cardText("jump off a bridge").build()
        );
    }

    @Test
    void drawRandomCard_ShouldReturnCardText() {
        // Given
        when(cardRepository.findByDeck(testDeck)).thenReturn(testCards);
        when(drawnCardRepository.findDrawnCardIdsBySessionId(1L)).thenReturn(Collections.emptyList());
        when(drawnCardRepository.save(any(DrawnCardEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        String result = cardDrawer.drawRandomCard(testSession, testDeck);

        // Then
        assertNotNull(result);
        assertTrue(result.equals("drink water") ||
                result.equals("eat a banana") ||
                result.equals("jump off a bridge"));
        verify(cardRepository).findByDeck(testDeck);
        verify(drawnCardRepository).findDrawnCardIdsBySessionId(1L);
        verify(drawnCardRepository).save(any(DrawnCardEntity.class));
    }

    @Test
    void drawRandomCard_ShouldNotDrawSameCardTwice() {
        // Given
        when(cardRepository.findByDeck(testDeck)).thenReturn(testCards);
        when(drawnCardRepository.findDrawnCardIdsBySessionId(1L)).thenReturn(Collections.emptyList());

        ArgumentCaptor<DrawnCardEntity> firstCaptor = ArgumentCaptor.forClass(DrawnCardEntity.class);
        when(drawnCardRepository.save(any(DrawnCardEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When - draw first card
        String firstResult = cardDrawer.drawRandomCard(testSession, testDeck);
        assertNotNull(firstResult);

        // Capture which card was drawn first
        verify(drawnCardRepository).save(firstCaptor.capture());
        Long firstCardId = firstCaptor.getValue().getCard().getId();

        // Reset mocks for second draw
        reset(drawnCardRepository);

        // Second draw should see the first card as already drawn
        when(drawnCardRepository.findDrawnCardIdsBySessionId(1L)).thenReturn(Collections.singletonList(firstCardId));
        when(drawnCardRepository.save(any(DrawnCardEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When - draw second card (should not be the first one)
        String secondResult = cardDrawer.drawRandomCard(testSession, testDeck);

        // Then
        assertNotNull(secondResult);
        assertNotEquals(firstResult, secondResult);

        // Verify the second card is different from the first
        ArgumentCaptor<DrawnCardEntity> secondCaptor = ArgumentCaptor.forClass(DrawnCardEntity.class);
        verify(drawnCardRepository).save(secondCaptor.capture());
        assertNotEquals(firstCardId, secondCaptor.getValue().getCard().getId());
    }

    @Test
    void drawRandomCard_WhenAllCardsDrawn_ShouldResetDeck() {
        // Given
        when(cardRepository.findByDeck(testDeck)).thenReturn(testCards);

        // All cards are already drawn
        when(drawnCardRepository.findDrawnCardIdsBySessionId(1L))
                .thenReturn(Arrays.asList(1L, 2L, 3L));

        when(drawnCardRepository.save(any(DrawnCardEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        String result = cardDrawer.drawRandomCard(testSession, testDeck);

        // Then
        assertNotNull(result);
        // Verify that drawn cards were deleted (deck reset)
        verify(drawnCardRepository).deleteBySession_Id(1L);
        // Verify that a new card was saved (new draw after reset)
        verify(drawnCardRepository).save(any(DrawnCardEntity.class));
    }

    @Test
    void drawRandomCard_ShouldSaveDrawnCardWithCorrectSession() {
        // Given
        when(cardRepository.findByDeck(testDeck)).thenReturn(testCards);
        when(drawnCardRepository.findDrawnCardIdsBySessionId(1L)).thenReturn(Collections.emptyList());
        when(drawnCardRepository.save(any(DrawnCardEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ArgumentCaptor<DrawnCardEntity> captor = ArgumentCaptor.forClass(DrawnCardEntity.class);

        // When
        cardDrawer.drawRandomCard(testSession, testDeck);

        // Then
        verify(drawnCardRepository).save(captor.capture());
        DrawnCardEntity savedCard = captor.getValue();
        assertEquals(testSession.getId(), savedCard.getSession().getId());
        assertNotNull(savedCard.getCard());
        assertTrue(testCards.contains(savedCard.getCard()));
    }

    @Test
    void drawRandomCard_WithPartialDeckDrawn_ShouldOnlyDrawFromRemaining() {
        // Given
        when(cardRepository.findByDeck(testDeck)).thenReturn(testCards);

        // Card 1 is already drawn
        when(drawnCardRepository.findDrawnCardIdsBySessionId(1L))
                .thenReturn(List.of(1L));

        when(drawnCardRepository.save(any(DrawnCardEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        String result = cardDrawer.drawRandomCard(testSession, testDeck);

        // Then
        assertNotNull(result);
        // Should be one of the remaining cards (not "drink water" which is card 1)
        assertTrue(result.equals("eat a banana") || result.equals("jump off a bridge"));

        ArgumentCaptor<DrawnCardEntity> captor = ArgumentCaptor.forClass(DrawnCardEntity.class);
        verify(drawnCardRepository).save(captor.capture());
        // Verify the drawn card is not card 1
        assertNotEquals(1L, captor.getValue().getCard().getId());
    }

}
