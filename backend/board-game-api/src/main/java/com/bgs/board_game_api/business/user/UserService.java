package com.bgs.board_game_api.business.user;

import com.bgs.board_game_api.domain.userDTO.*;

public interface UserService {
    // Get user implementations
    UserData getUser(long userId);
    GetAllUsersResponse getUsers(GetAllUsersRequest request);

    // Create account, log in and log out
    RegisterResponse registerUser(RegisterRequest request);
    LogInResponse loginUser(LogInRequest request);
    void logoutUser(LogOutRequest request);

    // Update methods
    void updateUserProfile(UpdateUserProfileRequest request);
    void updateUserEmail(UpdateUserEmailRequest request);
    void updateUserPassword(UpdateUserPasswordRequest request);

    // Delete method
    void deleteUser(long userId);
}
