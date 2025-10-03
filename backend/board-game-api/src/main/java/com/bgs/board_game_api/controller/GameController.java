package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.game.GameService;
import com.bgs.board_game_api.domain.gameDTO.GameData;
import com.bgs.board_game_api.domain.gameDTO.GetAllGamesRequest;
import com.bgs.board_game_api.domain.gameDTO.GetAllGamesResponse;
import com.bgs.board_game_api.domain.gameDTO.CreateGameRequest;
import com.bgs.board_game_api.domain.gameDTO.CreateGameResponse;
import com.bgs.board_game_api.domain.gameDTO.UpdateGameRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/games")
@AllArgsConstructor
public class GameController {
    private final GameService gameService;

    @GetMapping("{id}")
    public ResponseEntity<GameData> getGame(@PathVariable long id) {
        GameData gameData = gameService.getGame(id);
        return ResponseEntity.ok(gameData);
    }

    @GetMapping
    public ResponseEntity<GetAllGamesResponse> getAllGames(
            @RequestParam(value = "gameId", required = false) Long gameId) {
        GetAllGamesRequest request = GetAllGamesRequest.builder().gameId(gameId).build();
        GetAllGamesResponse response = gameService.getGames(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CreateGameResponse> createGame(@RequestBody @Valid CreateGameRequest request) {
        CreateGameResponse response = gameService.createGame(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("{id}")
    public ResponseEntity<Void> updateGame(@PathVariable("id") long id,
            @RequestBody @Valid UpdateGameRequest request) {
        request.setId(id);
        gameService.updateGame(request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteGame(@PathVariable long id) {
        gameService.deleteGame(id);
        return ResponseEntity.noContent().build();
    }
}
