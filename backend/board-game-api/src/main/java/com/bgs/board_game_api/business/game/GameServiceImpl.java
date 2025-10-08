package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.domain.gameDTO.*;
import com.bgs.board_game_api.enums.TileActionType;
import com.bgs.board_game_api.enums.WinConditionType;
import com.bgs.board_game_api.exception.GameNotFoundException;
import com.bgs.board_game_api.persistence.GameRepository;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameTileEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final GameTileRepository gameTileRepository;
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
    @Transactional
    public CreateGameResponse createGame(CreateGameRequest request) {
        // Validate creator exists
        if (!userRepository.existsById(request.getCreatorId())) {
            throw new IllegalArgumentException("Creator user does not exist");
        }

        // Validate tile positions and teleport targets
        validateTiles(request.getTiles());

        // Create game entity with default win condition
        GameEntity gameEntity = GameEntity.builder()
                .gameName(request.getGameName())
                .description(request.getGameDescription())
                .creatorId(request.getCreatorId())
                .winConditionType(WinConditionType.REACH_END) // Default win condition
                .build();

        GameEntity savedGame = gameRepository.save(gameEntity);

        // Create and save tiles
        List<GameTileEntity> tileEntities = createTileEntities(savedGame, request.getTiles());
        gameTileRepository.saveAll(tileEntities);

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

    // Validates tile positions and teleport targets
    private void validateTiles(List<GameTileDTO> tiles) {
        if (tiles == null || tiles.isEmpty()) {
            throw new IllegalArgumentException("Game must have at least one tile");
        }

        int totalTiles = tiles.size();

        // Validate positions are sequential starting from 0
        // Sort tiles by position first, then validate
        List<GameTileDTO> sortedTiles = tiles.stream()
                .sorted((t1, t2) -> Integer.compare(t1.getPosition(), t2.getPosition()))
                .collect(Collectors.toList());

        for (int i = 0; i < totalTiles; i++) {
            GameTileDTO tile = sortedTiles.get(i);
            if (tile.getPosition() == null || tile.getPosition() != i) {
                throw new IllegalArgumentException("Tile positions must be sequential starting from 0");
            }
        }

        // Validate teleport targets
        for (GameTileDTO tile : tiles) {
            if (tile.getActionType() == TileActionType.TELEPORT) {
                if (tile.getActionValue() == null || tile.getActionValue() < 0 || tile.getActionValue() >= totalTiles) {
                    throw new IllegalArgumentException(
                            "Teleport target must be a valid tile position (0 to " + (totalTiles - 1) + ")");
                }
            }
        }
    }

    // Creates GameTileEntity objects from GameTileDTO list
    private List<GameTileEntity> createTileEntities(GameEntity game, List<GameTileDTO> tileDTOs) {
        return tileDTOs.stream()
                .sorted((t1, t2) -> Integer.compare(t1.getPosition(), t2.getPosition()))
                .map(tileDTO -> GameTileEntity.builder()
                        .game(game)
                        .position(tileDTO.getPosition())
                        .actionType(tileDTO.getActionType())
                        .actionValue(tileDTO.getActionValue())
                        .build())
                .collect(Collectors.toList());
    }
}
