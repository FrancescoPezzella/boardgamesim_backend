package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.business.user.GetUserEmail;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.common.enums.WinConditionType;
import com.bgs.board_game_api.common.exception.ForbiddenException;
import com.bgs.board_game_api.common.exception.GameNotFoundException;
import com.bgs.board_game_api.dto.game.*;
import com.bgs.board_game_api.mapper.GameMapper;
import com.bgs.board_game_api.persistence.DeckRepository;
import com.bgs.board_game_api.persistence.GameRepository;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.DeckEntity;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameTileEntity;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class GameServiceImpl implements GameService {

    private final UserRepository userRepository;
    private final GameRepository gameRepository;
    private final GameTileRepository gameTileRepository;
    private final GameSessionRepository gameSessionRepository;
    private final DeckRepository deckRepository;

    @Override
    public GameDto getGame(long gameId) {
        return gameRepository.findById(gameId)
                .map(GameMapper::toDto)
                .orElseThrow(() -> new GameNotFoundException(gameId));
    }

    @Override
    public GetAllGamesResponse getGames(GetAllGamesRequest request) {
        List<GameDto> games = gameRepository.findAll()
                .stream()
                .map(GameMapper::toDto)
                .collect(Collectors.toList());

        return GetAllGamesResponse.builder()
                .games(games)
                .totalCount(games.size())
                .build();
    }

    @Override
    @Transactional
    public CreateGameResponse createGame(GameRequest request) {
        // Get current authenticated user
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        // Validate tile positions and teleport targets
        validateTiles(request.getTiles());

        // Load deck entity if deckType is provided
        DeckEntity deckEntity = null;
        if (request.getDeckType() != null) {
            deckEntity = deckRepository.findByDeckType(request.getDeckType())
                    .orElseThrow(() -> new IllegalArgumentException("Deck type not found: " + request.getDeckType()));
        }

        // Create game entity with default win condition
        GameEntity gameEntity = GameEntity.builder()
                .gameName(request.getGameName())
                .description(request.getGameDescription())
                .creator(currentUser)
                .winConditionType(WinConditionType.REACH_END) // Default win condition
                .diceType(request.getDiceType())
                .deck(deckEntity)
                .build();

        GameEntity savedGame = gameRepository.save(gameEntity);

        // Create and save tiles
        List<GameTileEntity> tileEntities = GameMapper.toTileEntities(savedGame, request.getTiles());
        gameTileRepository.saveAll(tileEntities);

        return CreateGameResponse.builder()
                .gameId(savedGame.getId())
                .gameName(savedGame.getGameName())
                .gameDescription(savedGame.getDescription())
                .creatorId(savedGame.getCreator().getId())
                .createdAt(savedGame.getCreatedAt())
                .message("Game created successfully")
                .build();
    }

    @Override
    @Transactional
    public void updateGame(long gameId, GameRequest request) {
        // Get current authenticated user
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        // Load existing game
        GameEntity existingGame = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));

        // Verify ownership
        if (!existingGame.getCreator().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You do not have permission to edit this game");
        }

        // Check if there are any active sessions for this game
        List<GameSessionEntity> activeSessions = gameSessionRepository
                .findByGame_IdAndStatusIn(gameId,
                        Arrays.asList(GameStatus.NOT_STARTED, GameStatus.IN_PROGRESS));

        if (!activeSessions.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot update game while active game sessions exist. " +
                            "Please wait for all active sessions to finish before updating the game.");
        }

        // Validate tiles
        validateTiles(request.getTiles());

        // Load deck entity if deckType is provided
        DeckEntity deckEntity = null;
        if (request.getDeckType() != null) {
            deckEntity = deckRepository.findByDeckType(request.getDeckType())
                    .orElseThrow(() -> new IllegalArgumentException("Deck type not found: " + request.getDeckType()));
        }

        // Update game fields (but NOT creator)
        existingGame.setGameName(request.getGameName());
        existingGame.setDescription(request.getGameDescription());
        existingGame.setDiceType(request.getDiceType());
        existingGame.setDeck(deckEntity);

        // Delete existing tiles and create new ones
        gameTileRepository.deleteAll(existingGame.getTiles());
        existingGame.getTiles().clear();

        List<GameTileEntity> newTiles = GameMapper.toTileEntities(existingGame, request.getTiles());
        existingGame.getTiles().addAll(newTiles);

        gameRepository.save(existingGame);
    }

    @Override
    @Transactional
    public void deleteGame(long gameId) {
        // Get current authenticated user
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        // Load game
        GameEntity game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));

        // Verify ownership
        if (!game.getCreator().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You do not have permission to delete this game");
        }

        // Check if there are any active sessions for this game
        List<GameSessionEntity> activeSessions = gameSessionRepository
                .findByGame_IdAndStatusIn(gameId,
                        Arrays.asList(GameStatus.NOT_STARTED, GameStatus.IN_PROGRESS));

        if (!activeSessions.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete game while active game sessions exist. " +
                            "Please wait for all active sessions to finish before deleting the game.");
        }

        gameRepository.deleteById(gameId);
    }

    // Validates tile positions and teleport targets
    private void validateTiles(List<GameTileDto> tiles) {
        if (tiles == null || tiles.isEmpty()) {
            throw new IllegalArgumentException("Game must have at least one tile");
        }

        int totalTiles = tiles.size();

        // Validate positions are sequential starting from 0
        // Sort tiles by position first, then validate
        List<GameTileDto> sortedTiles = tiles.stream()
                .sorted(Comparator.comparingInt(GameTileDto::getPosition))
                .toList();

        for (int i = 0; i < totalTiles; i++) {
            GameTileDto tile = sortedTiles.get(i);
            if (tile.getPosition() == null || tile.getPosition() != i) {
                throw new IllegalArgumentException("Tile positions must be sequential starting from 0");
            }
        }

        // Validate teleport targets
        for (GameTileDto tile : tiles) {
            if (tile.getActionType() == TileActionType.TELEPORT) {
                if (tile.getActionValue() == null || tile.getActionValue() < 0 || tile.getActionValue() >= totalTiles) {
                    throw new IllegalArgumentException(
                            "Teleport target must be a valid tile position (0 to " + (totalTiles - 1) + ")");
                } else if (tile.getActionValue().equals(tile.getPosition())) {
                    throw new IllegalArgumentException(
                            "Teleport target can't be itself");
                }
            }
        }
    }

}
