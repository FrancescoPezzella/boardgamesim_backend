package com.bgs.board_game_api.domain.sessionDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JoinSessionResponse {
    private Long sessionId;
    private Integer currentPlayerCount;
    private String message;
}
