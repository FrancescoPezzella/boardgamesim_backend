package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.interfaces.game.*;
import com.bgs.board_game_api.domain.game.GameData;
import com.bgs.board_game_api.domain.game.GetAllGamesRequest;
import com.bgs.board_game_api.domain.game.GetAllGamesResponse;
import com.bgs.board_game_api.domain.game.CreateGameRequest;
import com.bgs.board_game_api.domain.game.CreateGameResponse;
import com.bgs.board_game_api.domain.game.UpdateGameRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/games")
@AllArgsConstructor
public class GameController {
    private final GetGameUseCase getGameUseCase;
    private final GetAllGamesUseCase getAllGamesUseCase;
    private final CreateGameUseCase createGameUseCase;
    private final UpdateGameUseCase updateGameUseCase;
    private final DeleteGameUseCase deleteGameUseCase;

    @GetMapping("{id}")
    public ResponseEntity<GameData> getGame(@PathVariable long id) {
        GameData gameData = getGameUseCase.getGame(id);
        return ResponseEntity.ok(gameData);
    }

    @GetMapping
    public ResponseEntity<GetAllGamesResponse> getAllGames(
            @RequestParam(value = "gameId", required = false) Long gameId) {
        GetAllGamesRequest request = GetAllGamesRequest.builder().gameId(gameId).build();
        GetAllGamesResponse response = getAllGamesUseCase.getGames(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CreateGameResponse> createGame(@RequestBody @Valid CreateGameRequest request) {
        CreateGameResponse response = createGameUseCase.createGame(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("{id}")
    public ResponseEntity<Void> updateGame(@PathVariable("id") long id,
            @RequestBody @Valid UpdateGameRequest request) {
        request.setId(id);
        updateGameUseCase.updateGame(request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteGame(@PathVariable long id) {
        deleteGameUseCase.deleteGame(id);
        return ResponseEntity.noContent().build();
    }
}
