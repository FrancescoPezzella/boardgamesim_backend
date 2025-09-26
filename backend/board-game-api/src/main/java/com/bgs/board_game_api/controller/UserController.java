package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.DeleteUserUseCase;
import com.bgs.board_game_api.business.GetAllUsersUseCase;
import com.bgs.board_game_api.business.GetUserUseCase;
import com.bgs.board_game_api.business.UpdateUserEmailUseCase;
import com.bgs.board_game_api.business.UpdateUserPasswordUseCase;
import com.bgs.board_game_api.business.UpdateUserProfileUseCase;
import com.bgs.board_game_api.domain.user.GetAllUsersRequest;
import com.bgs.board_game_api.domain.user.GetAllUsersResponse;
import com.bgs.board_game_api.domain.user.UpdateUserEmailRequest;
import com.bgs.board_game_api.domain.user.UpdateUserPasswordRequest;
import com.bgs.board_game_api.domain.user.UpdateUserProfileRequest;
import com.bgs.board_game_api.domain.user.UserData;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@AllArgsConstructor
public class UserController {
    private final GetUserUseCase getUserUseCase;
    private final GetAllUsersUseCase getAllUsersUseCase;
    private final UpdateUserProfileUseCase updateUserProfileUseCase;
    private final UpdateUserEmailUseCase updateUserEmailUseCase;
    private final UpdateUserPasswordUseCase updateUserPasswordUseCase;
    private final DeleteUserUseCase deleteUserUseCase;

    @GetMapping("{id}")
    public ResponseEntity<UserData> getUser(@PathVariable long id) {
        UserData userData = getUserUseCase.getUser(id);
        return ResponseEntity.ok(userData);
    }

    @GetMapping
//    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GetAllUsersResponse> getAllUsers(
            @RequestParam(value = "user", required = false) String userId) {
        GetAllUsersRequest request = GetAllUsersRequest.builder().userId(userId).build();
        GetAllUsersResponse response = getAllUsersUseCase.getUsers(request);
        return ResponseEntity.ok(response);
    }

//    @GetMapping("/me")
////    @PreAuthorize("hasRole('USER')")
//    public ResponseEntity<UserData> getCurrentUser() {
//        UserData userData = getUserUseCase.getCurrentUser();
//        return ResponseEntity.ok(userData);
//    }

    @PutMapping("{id}/profile")
    public ResponseEntity<Void> updateUserProfile(@PathVariable("id") long id,
            @RequestBody @Valid UpdateUserProfileRequest request) {
        request.setId(id);
        updateUserProfileUseCase.updateUserProfile(request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("{id}/email")
    public ResponseEntity<Void> updateUserEmail(@PathVariable("id") long id,
            @RequestBody @Valid UpdateUserEmailRequest request) {
        request.setId(id);
        updateUserEmailUseCase.updateUserEmail(request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("{id}/password")
    public ResponseEntity<Void> updateUserPassword(@PathVariable("id") long id,
                                                   @RequestBody @Valid UpdateUserPasswordRequest request) {
        request.setId(id);
        updateUserPasswordUseCase.updateUserPassword(request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable long userId) {
        deleteUserUseCase.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}
