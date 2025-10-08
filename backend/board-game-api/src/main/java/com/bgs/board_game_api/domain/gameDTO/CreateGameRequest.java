package com.bgs.board_game_api.domain.gameDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateGameRequest {
    @NotBlank(message = "Game name is required")
    @Size(min = 1, max = 100, message = "Game name must be between 1 and 100 characters")
    private String gameName;

    @NotBlank(message = "Game description is required")
    @Size(min = 1, max = 500, message = "Game description must be between 1 and 500 characters")
    private String gameDescription;

    @NotNull(message = "Creator ID is required")
    private Long creatorId;

    @NotNull(message = "Tiles list is required")
    @Size(min = 5, message = "Game must have at least 5 tiles")
    @Valid
    private List<GameTileDTO> tiles;
}
