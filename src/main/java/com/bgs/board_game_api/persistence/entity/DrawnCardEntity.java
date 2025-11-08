package com.bgs.board_game_api.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "drawn_cards", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "session_id", "card_id" })
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DrawnCardEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private GameSessionEntity session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id", nullable = false)
    private CardEntity card;

    @Column(name = "drawn_at", nullable = false, updatable = false)
    private LocalDateTime drawnAt;

    @PrePersist
    protected void onCreate() {
        drawnAt = LocalDateTime.now();
    }

}


