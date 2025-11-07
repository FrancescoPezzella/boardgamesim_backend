package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.game.GameService;
import com.bgs.board_game_api.dto.game.*;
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
    public ResponseEntity<GameDto> getGame(@PathVariable long id) {
        GameDto gameDto = gameService.getGame(id);
        return ResponseEntity.ok(gameDto);
    }

    @GetMapping
    public ResponseEntity<GetAllGamesResponse> getAllGames() {
        GetAllGamesResponse response = gameService.getGames();
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CreateGameResponse> createGame(@RequestBody @Valid CreateGameRequest request) {
        CreateGameResponse response = gameService.createGame(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("{id}")
    public ResponseEntity<Void> updateGame(@PathVariable("id") long id,
            @RequestBody @Valid CreateGameRequest request) {
        gameService.updateGame(id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteGame(@PathVariable long id) {
        gameService.deleteGame(id);
        return ResponseEntity.noContent().build();
    }
}
