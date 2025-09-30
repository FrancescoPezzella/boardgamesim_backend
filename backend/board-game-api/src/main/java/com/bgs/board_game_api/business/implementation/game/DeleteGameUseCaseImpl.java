package com.bgs.board_game_api.business.implementation.game;

import com.bgs.board_game_api.business.interfaces.game.DeleteGameUseCase;
import com.bgs.board_game_api.persistence.GameDataRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DeleteGameUseCaseImpl implements DeleteGameUseCase {
    private final GameDataRepository gameDataRepository;

    @Override
    public void deleteGame(long gameId) { this.gameDataRepository.deleteById(gameId); }
}
