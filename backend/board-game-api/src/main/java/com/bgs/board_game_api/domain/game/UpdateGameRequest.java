package com.bgs.board_game_api.domain.game;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateGameRequest {
    private Long id;

    @NotBlank(message = "Game name is required")
    @Size(min = 1, max = 100, message = "Game name must be between 1 and 100 characters")
    private String gameName;

    @NotBlank(message = "Game description is required")
    @Size(min = 1, max = 500, message = "Game description must be between 1 and 500 characters")
    private String gameDescription;

    // Should be the current LoggedIn user
    private String creator = "TestUser123";
}


