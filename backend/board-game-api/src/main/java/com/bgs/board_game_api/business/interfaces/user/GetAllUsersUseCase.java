package com.bgs.board_game_api.business.interfaces.user;

import com.bgs.board_game_api.domain.user.GetAllUsersRequest;
import com.bgs.board_game_api.domain.user.GetAllUsersResponse;

public interface GetAllUsersUseCase {
    GetAllUsersResponse getUsers(GetAllUsersRequest request);
}




