package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.user.UserService;
import com.bgs.board_game_api.domain.userDTO.GetAllUsersRequest;
import com.bgs.board_game_api.domain.userDTO.GetAllUsersResponse;
import com.bgs.board_game_api.domain.userDTO.UpdateUserEmailRequest;
import com.bgs.board_game_api.domain.userDTO.UpdateUserPasswordRequest;
import com.bgs.board_game_api.domain.userDTO.UpdateUserProfileRequest;
import com.bgs.board_game_api.domain.userDTO.UserData;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@AllArgsConstructor
public class UserController {
    private final UserService userService;

    // pipeline test

    @GetMapping("{id}")
    public ResponseEntity<UserData> getUser(@PathVariable long id) {
        UserData userData = userService.getUser(id);
        return ResponseEntity.ok(userData);
    }

    @GetMapping
    public ResponseEntity<GetAllUsersResponse> getAllUsers(
            @RequestParam(value = "userId", required = false) Long userId) {
        GetAllUsersRequest request = GetAllUsersRequest.builder().userId(userId).build();
        GetAllUsersResponse response = userService.getUsers(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("{id}/profile")
    public ResponseEntity<Void> updateUserProfile(@PathVariable("id") long id,
            @RequestBody @Valid UpdateUserProfileRequest request) {
        request.setId(id);
        userService.updateUserProfile(request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("{id}/email")
    public ResponseEntity<Void> updateUserEmail(@PathVariable("id") long id,
            @RequestBody @Valid UpdateUserEmailRequest request) {
        request.setId(id);
        userService.updateUserEmail(request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("{id}/password")
    public ResponseEntity<Void> updateUserPassword(@PathVariable("id") long id,
            @RequestBody @Valid UpdateUserPasswordRequest request) {
        request.setId(id);
        userService.updateUserPassword(request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
