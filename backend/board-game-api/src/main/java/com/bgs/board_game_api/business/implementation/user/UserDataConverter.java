package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.domain.user.UserData;
import com.bgs.board_game_api.persistence.entity.UserEntity;

final class UserDataConverter {
    private UserDataConverter() {

    }

    public static UserData convert(UserEntity entity) {
        return UserData.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .email(entity.getEmail())
                .lastLogin(entity.getLastLogin())
                .build();
    }
}
