package com.bgs.board_game_api.dto.gameplay;

import com.bgs.board_game_api.common.enums.GamePhase;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameStateDto {

    private Long sessionId;
    private Long currentTurnPlayerId;
    private String currentTurnPlayerUsername;
    private Integer currentTurnNumber;
    private GamePhase gamePhase;
    private Integer currentDiceRoll;
    private Integer pendingActionValue;
    
}

