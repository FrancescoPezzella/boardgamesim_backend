package com.bgs.board_game_api.domain.userDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUsernameRequest extends BaseUserRequest {
    @NotBlank(message = "Username is required")
    @Size(min = 1, max = 25, message = "Username must be between 1 and 25 characters")
    private String username;
}
