package com.bgs.board_game_api.business.implementation.game;

import com.bgs.board_game_api.business.CreateGameUseCase;
import com.bgs.board_game_api.domain.game.CreateGameRequest;
import com.bgs.board_game_api.domain.game.CreateGameResponse;
import com.bgs.board_game_api.persistence.GameDataRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class CreateGameUseCaseImpl implements CreateGameUseCase {
    private final GameDataRepository gameDataRepository;
    private final UserRepository userRepository;

    @Override
    public CreateGameResponse createGame(CreateGameRequest request) {

        if (!userRepository.existsById(request.getCreatorId())) {
            throw new IllegalArgumentException("Creator user does not exist");
        }

        GameEntity gameEntity = GameEntity.builder()
                .gameName(request.getGameName())
                .description(request.getGameDescription())
                .creatorId(request.getCreatorId())
                .build();

        GameEntity savedGame = gameDataRepository.save(gameEntity);

        return CreateGameResponse.builder()
                .gameId(savedGame.getId())
                .gameName(savedGame.getGameName())
                .gameDescription(savedGame.getDescription())
                .creatorId(savedGame.getCreatorId())
                .createdAt(savedGame.getCreatedAt())
                .message("Game created successfully")
                .build();
    }
}


