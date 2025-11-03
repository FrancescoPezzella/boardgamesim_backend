package com.bgs.board_game_api.business.user;

import com.bgs.board_game_api.dto.user.UserDto;
import com.bgs.board_game_api.persistence.entity.UserEntity;

final class UserDataConverter {
    private UserDataConverter() {
    }

    public static UserDto convert(UserEntity entity) {
        return UserDto.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .email(entity.getEmail())
                .lastLogin(entity.getLastLogin())
                .build();
    }
}
