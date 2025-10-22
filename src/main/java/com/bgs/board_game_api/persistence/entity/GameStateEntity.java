package com.bgs.board_game_api.persistence.entity;

import com.bgs.board_game_api.common.enums.GamePhase;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "game_states")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameStateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false, unique = true)
    private GameSessionEntity session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_turn_player_id")
    private GameSessionPlayerEntity currentTurnPlayer;

    @Column(name = "current_turn_number", nullable = false)
    private Integer currentTurnNumber;

    @Column(name = "game_phase")
    @Enumerated(EnumType.STRING)
    private GamePhase gamePhase;

    @Column(name = "pending_action_value")
    private Integer pendingActionValue;

    @Column(name = "current_dice_roll")
    private Integer currentDiceRoll;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }
}



