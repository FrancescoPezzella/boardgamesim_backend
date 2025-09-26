package com.bgs.board_game_api.domain.game;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameData {
    private Long gameId;
    private String gameName;
    private String gameDescription;
    private String creator;
}
