package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.business.game.util.GameCreationTileValidator;
import com.bgs.board_game_api.business.user.GetUserEmail;
import com.bgs.board_game_api.common.enums.GameStatus;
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

import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class GameServiceImpl implements GameService {

    private final GameCreationTileValidator gameCreationTileValidator;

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
    public GetAllGamesResponse getGames() {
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
    public CreateGameResponse createGame(CreateGameRequest request) {
        // Get current authenticated user
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        // Validate tile positions and teleport targets
        gameCreationTileValidator.validateTiles(request.getTiles());

        // Load deck entity if deckType is provided
        DeckEntity deckEntity = null;
        if (request.getDeckType() != null) {
            deckEntity = deckRepository.findByDeckType(request.getDeckType())
                    .orElseThrow(() -> new IllegalArgumentException("Deck type not found: " + request.getDeckType()));
        }

        GameEntity gameEntity = GameEntity.builder()
                .gameName(request.getGameName())
                .description(request.getGameDescription())
                .creator(currentUser)
                .diceType(request.getDiceType())
                .deck(deckEntity)
                .winConditionType(request.getWinConditionType())
                .build();

        GameEntity savedGame = gameRepository.save(gameEntity);

        List<GameTileEntity> tileEntities = GameMapper.toTileEntities(savedGame, request.getTiles());
        gameTileRepository.saveAll(tileEntities);

        // Handled by the mapper
        return GameMapper.toCreateResponse(savedGame, "Game created successfully");
    }

    @Override
    @Transactional
    public void updateGame(long gameId, CreateGameRequest request) {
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
        gameCreationTileValidator.validateTiles(request.getTiles());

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
}
