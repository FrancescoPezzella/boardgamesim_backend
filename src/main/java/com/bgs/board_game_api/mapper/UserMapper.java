package com.bgs.board_game_api.mapper;

import com.bgs.board_game_api.dto.user.UserDto;
import com.bgs.board_game_api.persistence.entity.UserEntity;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserDto toDto(UserEntity entity) {
        return UserDto.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .email(entity.getEmail())
                .lastLogin(entity.getLastLogin())
                .build();
    }

}

