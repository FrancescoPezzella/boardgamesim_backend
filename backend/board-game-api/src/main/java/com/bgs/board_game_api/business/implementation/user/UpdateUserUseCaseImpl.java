package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.business.interfaces.user.UpdateUserUseCase;
import com.bgs.board_game_api.domain.user.UpdateUserRequest;
import com.bgs.board_game_api.exception.UserNotFoundException;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UpdateUserUseCaseImpl implements UpdateUserUseCase {
    private UserRepository userRepository;

    @Override
    public void updateUser(UpdateUserRequest request) {
        // Check if user exists
        if (!userRepository.existsById(request.getId())) {
            throw new UserNotFoundException(request.getId());
        }

        UserEntity userEntity = UserEntity.builder()
                .id(request.getId())
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .lastLogin(request.getLastLogin())
                .build();

        userRepository.save(userEntity);
    }
}
