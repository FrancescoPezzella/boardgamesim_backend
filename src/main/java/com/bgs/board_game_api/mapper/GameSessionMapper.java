package com.bgs.board_game_api.mapper;

import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.dto.gameplay.GameFinishedDto;
import com.bgs.board_game_api.dto.session.SessionDto;
import com.bgs.board_game_api.dto.session.SessionPlayerData;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class GameSessionMapper {

    private GameSessionMapper() {
    }

    public static SessionDto toDto(GameSessionEntity entity) {
        List<SessionPlayerData> players = entity.getPlayers() != null
            ? entity.getPlayers().stream()
                    .map(GameSessionMapper::toPlayerDto)
                    .sorted(Comparator.comparing(SessionPlayerData::getPlayerOrder,
                                    Comparator.nullsLast(Comparator.naturalOrder())))
                    .collect(Collectors.toList()) : List.of();

        return SessionDto.builder()
                .sessionId(entity.getId())
                .sessionName(entity.getSessionName())
                .gameId(entity.getGame().getId())
                .gameName(entity.getGame().getGameName())
                .hostUserId(entity.getHost().getId())
                .hostUsername(entity.getHost().getUsername())
                .status(entity.getStatus())
                .minPlayers(entity.getMinPlayers())
                .maxPlayers(entity.getMaxPlayers())
                .currentPlayerCount(players.size())
                .winnerUserId(entity.getWinner() != null ? entity.getWinner().getId() : null)
                .winnerUsername(entity.getWinner() != null ? entity.getWinner().getUsername() : null)
                .createdAt(entity.getCreatedAt())
                .startedAt(entity.getStartedAt())
                .endedAt(entity.getEndedAt())
                .players(players)
                .build();
    }

    public static SessionPlayerData toPlayerDto(GameSessionPlayerEntity playerEntity) {
        return SessionPlayerData.builder()
            .userId(playerEntity.getUser().getId())
            .username(playerEntity.getUser().getUsername())
            .playerOrder(playerEntity.getPlayerOrder())
            .currentTilePosition(playerEntity.getCurrentTilePosition())
            .placement(playerEntity.getPlacement())
            .build();
    }

    public static GameFinishedDto toFinishedDto(GameSessionEntity entity) {
        boolean isFinished = entity.getStatus() == GameStatus.FINISHED;
        return GameFinishedDto.builder()
            .gameFinished(isFinished)
            .winnerUserId(isFinished && entity.getWinner() != null ? entity.getWinner().getId()
                            : null)
            .winnerUsername(isFinished && entity.getWinner() != null
                            ? entity.getWinner().getUsername()
                            : null)
            .build();
    }

}
