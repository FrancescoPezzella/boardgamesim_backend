package com.bgs.board_game_api.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUsernameRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 1, max = 25, message = "Username must be between 1 and 25 characters")
    private String username;

}
