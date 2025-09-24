package com.bgs.board_game_api.business.implementation;

import com.bgs.board_game_api.business.RegisterUseCase;
import com.bgs.board_game_api.domain.RegisterRequest;
import com.bgs.board_game_api.domain.RegisterResponse;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class RegisterUseCaseImpl implements RegisterUseCase {
    private UserRepository userRepository;

    @Override
    public RegisterResponse registerUser(RegisterRequest request) {
        UserEntity userEntity = UserEntity.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .lastLogin(request.getLastLogin())
                .build();

        UserEntity savedUser = userRepository.save(userEntity);

        return RegisterResponse.builder()
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .password(savedUser.getPassword())
                .lastLogin(savedUser.getLastLogin())
                .message("User successfully registered")
                .build();
    }
}
