package com.bgs.board_game_api.domain.gameDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameData {
    private Long gameId;
    private String gameName;
    private String gameDescription;
    private Long creatorId;
    private List<GameTileRequest> tiles;
}
