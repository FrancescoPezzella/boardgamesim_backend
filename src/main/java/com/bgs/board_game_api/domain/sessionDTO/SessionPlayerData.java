package com.bgs.board_game_api.domain.sessionDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionPlayerData {
    private Long userId;
    private String username;
    private Integer playerOrder;
    private Integer currentTilePosition;
    private Integer placement;
}
