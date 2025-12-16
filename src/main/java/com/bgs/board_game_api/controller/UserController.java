package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.user.UserService;
import com.bgs.board_game_api.dto.user.GetAllUsersResponse;
import com.bgs.board_game_api.dto.user.UpdateUserEmailRequest;
import com.bgs.board_game_api.dto.user.UpdateUserPasswordRequest;
import com.bgs.board_game_api.dto.user.UpdateUsernameRequest;
import com.bgs.board_game_api.dto.user.UserDto;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@AllArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("{id}")
    public ResponseEntity<UserDto> getUser(@PathVariable long id) {
        UserDto userDto = userService.getUser(id);
        return ResponseEntity.ok(userDto);
    }

    @GetMapping
    public ResponseEntity<GetAllUsersResponse> getAllUsers() {
        GetAllUsersResponse response = userService.getUsers();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/username")
    public ResponseEntity<Void> updateUserUsername(@RequestBody @Valid UpdateUsernameRequest request) {
        userService.updateUsername(request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/email")
    public ResponseEntity<Void> updateUserEmail(@RequestBody @Valid UpdateUserEmailRequest request) {
        userService.updateUserEmail(request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/password")
    public ResponseEntity<Void> updateUserPassword(@RequestBody @Valid UpdateUserPasswordRequest request) {
        userService.updateUserPassword(request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping()
    public ResponseEntity<Void> deleteUser() {
        userService.deleteCurrentUser();
        return ResponseEntity.noContent().build();
    }
}
