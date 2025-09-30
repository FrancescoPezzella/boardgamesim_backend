package com.bgs.board_game_api.business.implementation.game;

import com.bgs.board_game_api.business.interfaces.game.GetAllGamesUseCase;
import com.bgs.board_game_api.domain.game.GameData;
import com.bgs.board_game_api.domain.game.GetAllGamesRequest;
import com.bgs.board_game_api.domain.game.GetAllGamesResponse;
import com.bgs.board_game_api.persistence.GameDataRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class GetAllGamesUseCaseImpl implements GetAllGamesUseCase {
    private GameDataRepository gameDataRepository;

    @Override
    public GetAllGamesResponse getGames(GetAllGamesRequest request) {
        List<GameData> games = gameDataRepository.findAll()
                .stream()
                .map(GameDataConverter::convert)
                .collect(Collectors.toList());

        return GetAllGamesResponse.builder()
                .games(games)
                .totalCount(games.size())
                .build();
    }
}

