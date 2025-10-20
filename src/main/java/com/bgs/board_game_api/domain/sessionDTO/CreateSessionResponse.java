package com.bgs.board_game_api.domain.sessionDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSessionResponse {
    private Long sessionId;
    private String sessionName;
    private Long gameId;
    private String gameName;
    private Long hostUserId;
    private Integer minPlayers;
    private Integer maxPlayers;
    private LocalDateTime createdAt;
    private String message;
}
