package com.bgs.board_game_api.business.interfaces.user;

import com.bgs.board_game_api.domain.user.UpdateUserPasswordRequest;

public interface UpdateUserPasswordUseCase {
    void updateUserPassword(UpdateUserPasswordRequest request);
}




