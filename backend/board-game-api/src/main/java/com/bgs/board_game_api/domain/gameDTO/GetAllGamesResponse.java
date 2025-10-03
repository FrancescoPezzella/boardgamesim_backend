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
public class GetAllGamesResponse {
    private List<GameData> games;
    private long totalCount;
}


