package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.business.interfaces.user.UpdateUserEmailUseCase;
import com.bgs.board_game_api.domain.user.UpdateUserEmailRequest;
import com.bgs.board_game_api.exception.UserNotFoundException;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UpdateUserEmailUseCaseImpl implements UpdateUserEmailUseCase {
    private UserRepository userRepository;

    @Override
    public void updateUserEmail(UpdateUserEmailRequest request) {
        // Check if user exists
        UserEntity existingUser = userRepository.findById(request.getId())
                .orElseThrow(() -> new UserNotFoundException(request.getId()));

        // TODO: In a real application, you would:
        // 1. Check if the new email is already in use by another user
        // 2. Send verification email to the new email address
        // 3. Only update email after verification

        UserEntity updatedUser = UserEntity.builder()
                .id(request.getId())
                .username(existingUser.getUsername())
                .email(request.getEmail())
                .password(existingUser.getPassword())
                .lastLogin(existingUser.getLastLogin())
                .build();

        userRepository.save(updatedUser);
    }
}
