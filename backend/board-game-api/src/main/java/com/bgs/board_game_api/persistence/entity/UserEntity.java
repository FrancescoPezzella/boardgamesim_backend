package com.bgs.board_game_api.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

//@Entity
//@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {
    //    @Id
    //    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //    @Column(name = "username", nullable = false)
    private String username;

    //    @Column(name = "email", nullable = false)
    private String email;

    //    @Column(name = "password", nullable = false)
    private String password;

    //    @Column(name = "lastLogin", nullable = false)
    private LocalDateTime lastLogin;
}
