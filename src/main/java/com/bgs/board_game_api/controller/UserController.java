package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.user.UserService;
import com.bgs.board_game_api.dto.user.BaseUserRequest;
import com.bgs.board_game_api.dto.user.GetAllUsersResponse;
//import com.bgs.board_game_api.dto.user.UpdateUserEmailRequest;
//import com.bgs.board_game_api.dto.user.UpdateUserPasswordRequest;
//import com.bgs.board_game_api.dto.user.UpdateUsernameRequest;
import com.bgs.board_game_api.dto.user.UserDto;
//import jakarta.validation.Valid;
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
    public ResponseEntity<GetAllUsersResponse> getAllUsers(
            @RequestParam(value = "userId", required = false) Long userId) {
        BaseUserRequest request = BaseUserRequest.builder()
                .id(userId)
                .build();
        GetAllUsersResponse response = userService.getUsers(request);
        return ResponseEntity.ok(response);
    }

// 1. These methods allow any authenticated user to update anyone's profile
// 2. Profile should be username, for clarification
// 3. No front end implementation
//    @PutMapping("{id}/profile")
//    public ResponseEntity<Void> updateUserProfile(@PathVariable("id") long id,
//            @RequestBody @Valid UpdateUsernameRequest request) {
//        request.setId(id);
//        userService.updateUsername(request);
//        return ResponseEntity.noContent().build();
//    }
//
//    @PutMapping("{id}/email")
//    public ResponseEntity<Void> updateUserEmail(@PathVariable("id") long id,
//            @RequestBody @Valid UpdateUserEmailRequest request) {
//        request.setId(id);
//        userService.updateUserEmail(request);
//        return ResponseEntity.noContent().build();
//    }
//
//    @PutMapping("{id}/password")
//    public ResponseEntity<Void> updateUserPassword(@PathVariable("id") long id,
//            @RequestBody @Valid UpdateUserPasswordRequest request) {
//        request.setId(id);
//        userService.updateUserPassword(request);
//        return ResponseEntity.noContent().build();
//    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
