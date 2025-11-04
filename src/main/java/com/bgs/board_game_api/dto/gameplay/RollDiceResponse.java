package com.bgs.board_game_api.dto.gameplay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RollDiceResponse {

    private Integer diceRoll;
    private GameStateDto gameState;
    private String message;
    
}

