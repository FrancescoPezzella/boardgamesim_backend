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

    @PostMapping("/{sessionId}/roll")
    public ResponseEntity<RollDiceResponse> rollDice(@PathVariable long sessionId) {
        RollDiceResponse response = gameplayService.rollDice(sessionId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{sessionId}/move")
    public ResponseEntity<MovePlayerResponse> movePlayer(@PathVariable long sessionId) {
        MovePlayerResponse response = gameplayService.movePlayer(sessionId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{sessionId}/resolve-action")
    public ResponseEntity<ResolveActionResponse> resolveAction(@PathVariable long sessionId) {
        ResolveActionResponse response = gameplayService.resolveAction(sessionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sessionId}/state")
    public ResponseEntity<GameStateDto> getGameState(@PathVariable long sessionId) {
        GameStateDto gameState = gameplayService.getGameState(sessionId);
        return ResponseEntity.ok(gameState);
    }

}

