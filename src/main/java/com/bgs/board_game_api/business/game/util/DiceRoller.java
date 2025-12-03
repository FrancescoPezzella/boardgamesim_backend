package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.common.enums.DiceType;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class DiceRoller {

    private static final ThreadLocal<SecureRandom> SECURE_RANDOM =
            ThreadLocal.withInitial(SecureRandom::new);

    public int rollDice(DiceType diceType) {
        SecureRandom random = SECURE_RANDOM.get();
        return switch (diceType) {
            case D6 -> random.nextInt(6) + 1; // 1-6
            case D3 -> random.nextInt(3) + 1; // 1-3
            case D20 -> random.nextInt(20) + 1; // 1-20
        };
    }

}
