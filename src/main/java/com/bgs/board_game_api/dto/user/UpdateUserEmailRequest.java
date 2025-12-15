package com.bgs.board_game_api.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserEmailRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(min = 1, max = 100, message = "Email must be between 1 and 100 characters")
    private String email;

}
