package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.domain.gameDTO.*;
import com.bgs.board_game_api.exception.GameNotFoundException;
import com.bgs.board_game_api.persistence.GameRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final UserRepository userRepository;

    @Override
    public GameData getGame(long gameId) {
        return gameRepository.findById(gameId)
                .map(GameDataConverter::convert)
                .orElseThrow(() -> new GameNotFoundException(gameId));
    }

    @Override
    public GetAllGamesResponse getGames(GetAllGamesRequest request) {
        List<GameData> games = gameRepository.findAll()
                .stream()
                .map(GameDataConverter::convert)
                .collect(Collectors.toList());

        return GetAllGamesResponse.builder()
                .games(games)
                .totalCount(games.size())
                .build();
    }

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

        GameEntity savedGame = gameRepository.save(gameEntity);

        return CreateGameResponse.builder()
                .gameId(savedGame.getId())
                .gameName(savedGame.getGameName())
                .gameDescription(savedGame.getDescription())
                .creatorId(savedGame.getCreatorId())
                .createdAt(savedGame.getCreatedAt())
                .message("Game created successfully")
                .build();
    }

    @Override
    public void updateGame(UpdateGameRequest request) {
        // Check if game exists
        if (!gameRepository.existsById(request.getId())) {
            throw new GameNotFoundException(request.getId());
        }

        GameEntity gameEntity = GameEntity.builder()
                .id(request.getId())
                .gameName(request.getGameName())
                .description(request.getGameDescription())
                .creatorId(request.getCreatorId())
                .build();

        gameRepository.save(gameEntity);
    }

    @Override
    public void deleteGame(long gameId) {
        this.gameRepository.deleteById(gameId);
    }
}
