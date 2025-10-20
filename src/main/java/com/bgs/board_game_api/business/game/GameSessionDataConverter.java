package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.domain.sessionDTO.SessionData;
import com.bgs.board_game_api.domain.sessionDTO.SessionPlayerData;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

final class GameSessionDataConverter {
    private GameSessionDataConverter() {
    }

    public static SessionData convert(GameSessionEntity entity) {
        List<SessionPlayerData> players = entity.getPlayers() != null
                ? entity.getPlayers().stream()
                        .map(GameSessionDataConverter::convertPlayer)
                        .sorted(Comparator.comparing(SessionPlayerData::getPlayerOrder,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                        .collect(Collectors.toList())
                : List.of();

        return SessionData.builder()
                .sessionId(entity.getId())
                .sessionName(entity.getSessionName())
                .gameId(entity.getGame().getId())
                .gameName(entity.getGame().getGameName())
                .hostUserId(entity.getHost().getId())
                .hostUsername(entity.getHost().getUsername())
                .status(entity.getStatus())
                .turnNumber(entity.getTurnNumber())
                .currentTurnUserId(entity.getCurrentTurnUser() != null ? entity.getCurrentTurnUser().getId() : null)
                .currentTurnUsername(
                        entity.getCurrentTurnUser() != null ? entity.getCurrentTurnUser().getUsername() : null)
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

    public static SessionPlayerData convertPlayer(GameSessionPlayerEntity playerEntity) {
        return SessionPlayerData.builder()
                .userId(playerEntity.getUser().getId())
                .username(playerEntity.getUser().getUsername())
                .playerOrder(playerEntity.getPlayerOrder())
                .currentTilePosition(playerEntity.getCurrentTilePosition())
                .placement(playerEntity.getPlacement())
                .build();
    }
}
