package com.bgs.board_game_api.business.interfaces.user;

import com.bgs.board_game_api.domain.user.UserData;

public interface GetUserUseCase {
    UserData getUser(long userId);
}




