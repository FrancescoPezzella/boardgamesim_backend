package com.bgs.board_game_api.dto.game;

import com.bgs.board_game_api.common.enums.DiceType;
import com.bgs.board_game_api.common.enums.WinConditionType;
import com.bgs.board_game_api.persistence.entity.DeckEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameDto {

    private Long gameId;
    private String gameName;
    private String gameDescription;
    private String creatorName;
    private String diceTypeName;
    private String cardDeckName;
    private String winConditionName;
    private List<GameTileDto> tiles;

}
