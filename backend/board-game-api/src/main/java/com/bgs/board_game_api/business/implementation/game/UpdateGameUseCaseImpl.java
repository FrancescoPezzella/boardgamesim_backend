package com.bgs.board_game_api.business.implementation.game;

import com.bgs.board_game_api.business.interfaces.game.UpdateGameUseCase;
import com.bgs.board_game_api.domain.game.UpdateGameRequest;
import com.bgs.board_game_api.exception.GameNotFoundException;
import com.bgs.board_game_api.persistence.GameDataRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UpdateGameUseCaseImpl implements UpdateGameUseCase {
    private GameDataRepository gameDataRepository;

    @Override
    public void updateGame(UpdateGameRequest request) {
        // Check if game exists
        if (!gameDataRepository.existsById(request.getId())) {
            throw new GameNotFoundException(request.getId());
        }

        GameEntity gameEntity = GameEntity.builder()
                .id(request.getId())
                .gameName(request.getGameName())
                .description(request.getGameDescription())
                .creatorId(request.getCreatorId())
                .build();

        gameDataRepository.save(gameEntity);
    }
}