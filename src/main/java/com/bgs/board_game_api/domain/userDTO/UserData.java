package com.bgs.board_game_api.domain.userDTO;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserData {
    private Long id;
    private String username;
    private String email;
    private LocalDateTime lastLogin;
}
