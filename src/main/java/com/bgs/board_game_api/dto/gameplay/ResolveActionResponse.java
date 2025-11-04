package com.bgs.board_game_api.dto.gameplay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResolveActionResponse {

    private String actionResult; // Card text if DRAW_CARD, otherwise null
    private GameStateDto gameState;
    private String message;

}

