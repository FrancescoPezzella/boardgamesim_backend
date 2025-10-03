package com.bgs.board_game_api.domain.userDTO;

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
public class UpdateUserProfileRequest {
    private Long id;

    @NotBlank(message = "Username is required")
    @Size(min = 1, max = 25, message = "Username must be between 1 and 25 characters")
    private String username;
}
