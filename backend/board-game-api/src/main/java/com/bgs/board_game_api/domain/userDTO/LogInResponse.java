package com.bgs.board_game_api.domain.userDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogInResponse {
    private String accessToken;
    private String tokenType;
    private Long expiresIn; // in seconds (7 days)
    private UserInfo user;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        // Info returned
        private Long id;
        private String username;
        private String email;
    }
}
