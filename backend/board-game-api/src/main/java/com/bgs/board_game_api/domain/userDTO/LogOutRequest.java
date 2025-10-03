package com.bgs.board_game_api.domain.userDTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogOutRequest {
    @NotBlank(message = "Access token is required")
    private String accessToken;
}


