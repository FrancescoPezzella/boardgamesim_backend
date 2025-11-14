package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.game.GameplayService;
import com.bgs.board_game_api.dto.gameplay.*;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/gameplay")
@AllArgsConstructor
public class GameplayController {

    private final GameplayService gameplayService;

    @PostMapping("/roll/{sessionId}")
    public ResponseEntity<RollDiceResponse> rollDice(@PathVariable long sessionId) {
        RollDiceResponse response = gameplayService.rollDice(sessionId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/move/{sessionId}")
    public ResponseEntity<MovePlayerResponse> movePlayer(@PathVariable long sessionId) {
        MovePlayerResponse response = gameplayService.movePlayer(sessionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/state/{sessionId}")
    public ResponseEntity<GameStateDto> getGameState(@PathVariable long sessionId) {
        GameStateDto gameState = gameplayService.getGameState(sessionId);
        return ResponseEntity.ok(gameState);
    }

}

