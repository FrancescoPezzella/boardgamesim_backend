package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.GameEntity;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class FakeGameDataRepositoryImpl implements GameDataRepository {
    private static long NEXT_ID = 1;
    private final List<GameEntity> savedGames;

    public FakeGameDataRepositoryImpl() {
        this.savedGames = new ArrayList<>();
        // Test Data (Temporary)
        this.savedGames.add(GameEntity.builder()
                .id(1L)
                .gameName("Test Game 1")
                .description("This game tests your mind")
                .creator("John Doe")
                .build());
                NEXT_ID++;
        this.savedGames.add(GameEntity.builder()
                .id(2L)
                .gameName("Test Game 2")
                .description("This game is unbelievable")
                .creator("Jane Smith")
                .build());
                NEXT_ID++;
    }

    @Override
    public Optional<GameEntity> findById(Long id) {
        return this.savedGames.stream()
                .filter(gameEntity -> gameEntity.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<GameEntity> findAll() {
        return Collections.unmodifiableList(this.savedGames);
    }

    @Override
    public GameEntity save(GameEntity game) {
        if (game.getId() == null) {
            game.setId(NEXT_ID);
            NEXT_ID++;
            this.savedGames.add(game);
        } else {
            // Update existing game
            this.savedGames.removeIf(g -> g.getId().equals(game.getId()));
            this.savedGames.add(game);
        }
        return game;
    }

    @Override
    public void deleteById(Long id) {
        this.savedGames.removeIf(gameEntity -> gameEntity.getId().equals(id));
    }

    @Override
    public long count() {
        return this.savedGames.size();
    }

    @Override
    public boolean existsById(Long id) {
        return this.savedGames.stream()
                .anyMatch(gameEntity -> gameEntity.getId().equals(id));
    }
}
