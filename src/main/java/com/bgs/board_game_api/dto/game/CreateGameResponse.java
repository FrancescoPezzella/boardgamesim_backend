package com.bgs.board_game_api.dto.game;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CreateGameResponse extends GameDto {

    private LocalDateTime createdAt;
    private String message;

}
