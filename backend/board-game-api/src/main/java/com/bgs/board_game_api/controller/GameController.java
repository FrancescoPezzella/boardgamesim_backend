package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.GetGameUseCase;
import com.bgs.board_game_api.domain.GameData;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/games")
@AllArgsConstructor
public class GameController {
    private final GetGameUseCase getGameUseCase;

    @GetMapping("/{id}")
    public ResponseEntity<GameData> getGame(@PathVariable long id) {
        GameData gameData = getGameUseCase.getGame(id);
        return ResponseEntity.ok(gameData);
    }
}
