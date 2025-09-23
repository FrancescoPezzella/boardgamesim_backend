package com.bgs.board_game_api.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Entity
//@Table(name = "games")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameEntity {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
//    @Column(name = "game_name", nullable = false)
    private String gameName;
    
//    @Column(name = "description")
    private String description;
    
//    @Column(name = "creator", nullable = false)
    private String creator;
}
