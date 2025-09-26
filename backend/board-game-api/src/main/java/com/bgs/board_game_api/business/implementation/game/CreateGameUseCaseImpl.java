package com.bgs.board_game_api.business.implementation.game;

import com.bgs.board_game_api.business.CreateGameUseCase;
import com.bgs.board_game_api.domain.game.CreateGameRequest;
import com.bgs.board_game_api.domain.game.CreateGameResponse;
import com.bgs.board_game_api.persistence.GameDataRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class CreateGameUseCaseImpl implements CreateGameUseCase {
    private GameDataRepository gameDataRepository;

    @Override
    public CreateGameResponse createGame(CreateGameRequest request) {
        GameEntity gameEntity = GameEntity.builder()
                .gameName(request.getGameName())
                .description(request.getGameDescription())
                .creator(request.getCreator())
                .build();

        GameEntity savedGame = gameDataRepository.save(gameEntity);

        return CreateGameResponse.builder()
                .gameId(savedGame.getId())
                .gameName(savedGame.getGameName())
                .gameDescription(savedGame.getDescription())
                .creator(savedGame.getCreator())
                .createdAt(LocalDateTime.now())
                .message("Game created successfully")
                .build();
    }
}


