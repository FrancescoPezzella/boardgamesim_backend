package com.bgs.board_game_api.business.util;

import com.bgs.board_game_api.business.game.util.DiceRoller;
import com.bgs.board_game_api.common.enums.DiceType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DiceRollerTest {

    @InjectMocks
    private DiceRoller diceRoller;

    @Test
    void rollDice_WithD6_ShouldReturnBetween1And6() {
        // When
        int result = diceRoller.rollDice(DiceType.D6);

        // Then
        assertTrue(result >= 1 && result <= 6, "D6 should roll between 1 and 6");
    }

}

