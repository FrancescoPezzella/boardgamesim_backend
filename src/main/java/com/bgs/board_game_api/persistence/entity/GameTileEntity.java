package com.bgs.board_game_api.persistence.entity;

import com.bgs.board_game_api.common.enums.TileActionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "game_tiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameTileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private GameEntity game;

    @Column(nullable = false)
    private Integer position; // Tile position in the game board

    @Column(name = "action_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private TileActionType actionType; // Move_Forward, Roll_Again etc

    @Column(name = "action_value")
    private Integer actionValue; // If (Move_Forward) then how many tiles 1, 2, ... 5 etc

}
