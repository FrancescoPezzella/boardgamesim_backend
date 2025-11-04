package com.bgs.board_game_api.dto.gameplay;

import com.bgs.board_game_api.common.enums.TileActionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MovePlayerResponse extends BaseGameplayResponse {

    private Integer newPosition;
    private TileActionType tileActionType;
    private Integer tileActionValue;

}
