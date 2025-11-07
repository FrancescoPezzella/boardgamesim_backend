package com.bgs.board_game_api.dto.game;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@SuperBuilder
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
