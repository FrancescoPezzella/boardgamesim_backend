package com.bgs.board_game_api.persistence.entity;

import com.bgs.board_game_api.common.enums.DiceType;
import com.bgs.board_game_api.common.enums.WinConditionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "games")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_name", nullable = false, length = 100)
    private String gameName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private UserEntity creator;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "win_condition_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private WinConditionType winConditionType; // Reach the end of the board, gain the most amount of points etc

    @Column(name = "dice_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private DiceType diceType; // "D6", "D20"

    // This column does NOT exist in games, it is owned by game_tiles
    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    @Builder.Default
    private List<GameTileEntity> tiles = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deck_id") // Nullable, because not all games utilize card tiles
    private DeckEntity deck;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

}
