package com.bgs.board_game_api.business;

import com.bgs.board_game_api.domain.user.UserData;

public interface GetUserUseCase {
    UserData getUser(long userId);
}




