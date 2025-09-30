package com.bgs.board_game_api.business.implementation.game;

import com.bgs.board_game_api.business.interfaces.game.GetGameUseCase;
import com.bgs.board_game_api.domain.game.GameData;
import com.bgs.board_game_api.exception.GameNotFoundException;
import com.bgs.board_game_api.persistence.GameDataRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class GetGameUseCaseImpl implements GetGameUseCase {
    private GameDataRepository gameDataRepository;

    @Override
    public GameData getGame(long gameId) {
        return gameDataRepository.findById(gameId)
                .map(GameDataConverter::convert)
                .orElseThrow(() -> new GameNotFoundException(gameId));
    }
}
