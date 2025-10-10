package com.bgs.board_game_api.domain.sessionDTO;

import com.bgs.board_game_api.common.enums.GameStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionData {
    private Long sessionId;
    private String sessionName;
    private Long gameId;
    private String gameName;
    private Long hostUserId;
    private String hostUsername;
    private GameStatus status;
    private Integer turnNumber;
    private Long currentTurnUserId;
    private String currentTurnUsername;
    private Integer minPlayers;
    private Integer maxPlayers;
    private Integer currentPlayerCount;
    private Long winnerUserId;
    private String winnerUsername;
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private List<SessionPlayerData> players;
}
