package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.game.GameSessionService;
import com.bgs.board_game_api.dto.session.CreateSessionRequest;
import com.bgs.board_game_api.dto.session.CreateSessionResponse;
import com.bgs.board_game_api.dto.session.JoinSessionResponse;
import com.bgs.board_game_api.dto.session.SessionDto;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sessions")
@AllArgsConstructor
public class GameSessionController {
    private final GameSessionService sessionService;

    @GetMapping("/available")
    public ResponseEntity<List<SessionDto>> getAvailableSessions(
            @RequestParam(value = "gameId", required = false) Long gameId) {
        List<SessionDto> sessions = sessionService.getAvailableSessions(gameId);
        return ResponseEntity.ok(sessions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionDto> getSession(@PathVariable long id) {
        SessionDto session = sessionService.getSession(id);
        return ResponseEntity.ok(session);
    }

    @GetMapping("/my-sessions")
    public ResponseEntity<List<SessionDto>> getUserSessions() {
        List<SessionDto> sessions = sessionService.getUserSessions();
        return ResponseEntity.ok(sessions);
    }

    @PostMapping
    public ResponseEntity<CreateSessionResponse> createSession(@RequestBody @Valid CreateSessionRequest request) {
        CreateSessionResponse response = sessionService.createSession(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<JoinSessionResponse> joinSession(@PathVariable long id) {
        JoinSessionResponse response = sessionService.joinSession(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}/leave")
    public ResponseEntity<Void> leaveSession(@PathVariable long id) {
        sessionService.leaveSession(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/randomize-turn-order")
    public ResponseEntity<Void> randomizeTurnOrder(@PathVariable long id) {
        sessionService.randomizeTurnOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Void> startSession(@PathVariable long id) {
        sessionService.startSession(id);
        return ResponseEntity.noContent().build();
    }
}
