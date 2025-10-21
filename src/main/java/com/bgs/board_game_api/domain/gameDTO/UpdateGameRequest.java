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
public class UpdateGameRequest {
    private Long id;

    @NotBlank(message = "Game name is required")
    @Size(min = 1, max = 100, message = "Game name must be between 1 and 100 characters")
    private String gameName;

    @NotBlank(message = "Game description is required")
    @Size(min = 1, max = 500, message = "Game description must be between 1 and 500 characters")
    private String gameDescription;

    @NotNull(message = "Tiles are required")
    @Valid
    private List<GameTileRequest> tiles;
}
