package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.GetGameUseCase;
import com.bgs.board_game_api.business.GetAllGamesUseCase;
import com.bgs.board_game_api.business.CreateGameUseCase;
import com.bgs.board_game_api.business.UpdateGameUseCase;
import com.bgs.board_game_api.domain.GameData;
import com.bgs.board_game_api.domain.GetAllGamesRequest;
import com.bgs.board_game_api.domain.GetAllGamesResponse;
import com.bgs.board_game_api.domain.CreateGameRequest;
import com.bgs.board_game_api.domain.CreateGameResponse;
import com.bgs.board_game_api.domain.UpdateGameRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/games")
@AllArgsConstructor
public class GameController {
    private final GetGameUseCase getGameUseCase;
    private final GetAllGamesUseCase getAllGamesUseCase;
    private final CreateGameUseCase createGameUseCase;
    private final UpdateGameUseCase updateGameUseCase;
    // private final DeleteGameUseCase deleteGameUseCase;

    @GetMapping("{id}")
    public ResponseEntity<GameData> getGame(@PathVariable long id) {
        GameData gameData = getGameUseCase.getGame(id);
        return ResponseEntity.ok(gameData);
    }

    @GetMapping
    public ResponseEntity<GetAllGamesResponse> getAllGames(
            @RequestParam(value = "game", required = false) String gameId) {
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

    // @DeleteMapping("{gameId}")
    // public ResponseEntity<Void> deleteGame(@PathVariable int gameId) {
    // deleteGameUseCase.deleteGame(gameId);
    // return ResponseEntity.noContent().build();
    // }
}
