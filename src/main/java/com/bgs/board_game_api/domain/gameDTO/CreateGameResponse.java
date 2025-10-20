package com.bgs.board_game_api.domain.gameDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateGameResponse {
    private Long gameId;
    private String gameName;
    private String gameDescription;
    private Long creatorId;
    private LocalDateTime createdAt;
    private String message;
}


