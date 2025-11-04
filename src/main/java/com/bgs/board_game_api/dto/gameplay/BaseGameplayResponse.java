package com.bgs.board_game_api.dto.gameplay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseGameplayResponse {

    private String message;
    private GameStateDto gameState;
    private GameFinishedDto gameFinishedDto;

}
