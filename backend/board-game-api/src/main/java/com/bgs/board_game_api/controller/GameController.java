package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.GetGameUseCase;
import com.bgs.board_game_api.business.GetAllGamesUseCase;
import com.bgs.board_game_api.domain.GameData;
import com.bgs.board_game_api.domain.GetAllGamesRequest;
import com.bgs.board_game_api.domain.GetAllGamesResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/games")
@AllArgsConstructor
public class GameController {
    private final GetGameUseCase getGameUseCase;
    private final GetAllGamesUseCase getAllGamesUseCase;

    @GetMapping("/{id}")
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
}
