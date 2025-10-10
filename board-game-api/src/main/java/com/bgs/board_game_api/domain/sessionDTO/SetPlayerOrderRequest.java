package com.bgs.board_game_api.domain.sessionDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SetPlayerOrderRequest {
    private Long userId;
    private Integer playerOrder;
}
