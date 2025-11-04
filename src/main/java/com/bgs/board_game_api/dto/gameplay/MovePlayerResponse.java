package com.bgs.board_game_api.dto.gameplay;

import com.bgs.board_game_api.common.enums.TileActionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovePlayerResponse {

    private Integer newPosition;
    private TileActionType tileActionType;
    private Integer tileActionValue;
    private Boolean gameFinished;
    private Long winnerUserId;
    private String winnerUsername;
    private GameStateDto gameState;
    private String message;

}

