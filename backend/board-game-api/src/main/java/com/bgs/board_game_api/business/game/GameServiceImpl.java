package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.domain.gameDTO.*;
import com.bgs.board_game_api.exception.GameNotFoundException;
import com.bgs.board_game_api.persistence.GameDataRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class GameServiceImpl implements GameService {
    private final GameDataRepository gameDataRepository;
    private final UserRepository userRepository;

    @Override
    public GameData getGame(long gameId) {
        return gameDataRepository.findById(gameId)
                .map(GameDataConverter::convert)
                .orElseThrow(() -> new GameNotFoundException(gameId));
    }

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

    @Override
    public void deleteGame(long gameId) {
        this.gameDataRepository.deleteById(gameId);
    }
}
