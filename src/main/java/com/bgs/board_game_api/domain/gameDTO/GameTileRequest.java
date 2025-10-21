package com.bgs.board_game_api.domain.gameDTO;

import com.bgs.board_game_api.common.enums.TileActionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameTileRequest {

    @NotNull(message = "Position is required")
    @Min(value = 0, message = "Position must be non-negative")
    private Integer position;

    @NotNull(message = "Action type is required")
    private TileActionType actionType;

    private Integer actionValue;
}

