package com.bgs.board_game_api.dto.user;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    private Long id;
    private String username;
    private String email;
    private Boolean hasAgreedToTermsOfService;
    private LocalDateTime lastLogin;

}
