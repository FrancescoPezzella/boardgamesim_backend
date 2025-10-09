package com.bgs.board_game_api.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "game_session_players")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameSessionPlayerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private GameSessionEntity session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "current_tile_position", nullable = false)
    private Integer currentTilePosition;

    @Column(name = "player_order", nullable = false)
    private Integer playerOrder;

    @Column(name = "placement")
    private Integer placement;
}
