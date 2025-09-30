package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.business.interfaces.user.UpdateUserPasswordUseCase;
import com.bgs.board_game_api.domain.user.UpdateUserPasswordRequest;
import com.bgs.board_game_api.exception.UserNotFoundException;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UpdateUserPasswordUseCaseImpl implements UpdateUserPasswordUseCase {
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    @Override
    public void updateUserPassword(UpdateUserPasswordRequest request) {
        // Check if user exists
        UserEntity existingUser = userRepository.findById(request.getId())
                .orElseThrow(() -> new UserNotFoundException(request.getId()));

        // Verify the current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), existingUser.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        // Hash the new password before storing
        String hashedNewPassword = passwordEncoder.encode(request.getNewPassword());

        UserEntity updatedUser = UserEntity.builder()
                .id(request.getId())
                .username(existingUser.getUsername())
                .email(existingUser.getEmail())
                .password(hashedNewPassword)
                .lastLogin(existingUser.getLastLogin())
                .build();

        userRepository.save(updatedUser);
    }
}
