package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.business.interfaces.user.UpdateUserProfileUseCase;
import com.bgs.board_game_api.domain.user.UpdateUserProfileRequest;
import com.bgs.board_game_api.exception.UserNotFoundException;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UpdateUserProfileUseCaseImpl implements UpdateUserProfileUseCase {
    private UserRepository userRepository;

    @Override
    public void updateUserProfile(UpdateUserProfileRequest request) {
        // Check if user exists
        if (!userRepository.existsById(request.getId())) {
            throw new UserNotFoundException(request.getId());
        }

        // Get existing user to preserve other fields
        UserEntity existingUser = userRepository.findById(request.getId())
                .orElseThrow(() -> new UserNotFoundException(request.getId()));

        // Update only the username
        UserEntity updatedUser = UserEntity.builder()
                .id(request.getId())
                .username(request.getUsername())
                .email(existingUser.getEmail())
                .password(existingUser.getPassword())
                .lastLogin(existingUser.getLastLogin())
                .build();

        userRepository.save(updatedUser);
    }
}
