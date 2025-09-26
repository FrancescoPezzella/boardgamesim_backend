package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.business.RegisterUseCase;
import com.bgs.board_game_api.domain.user.RegisterRequest;
import com.bgs.board_game_api.domain.user.RegisterResponse;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class RegisterUseCaseImpl implements RegisterUseCase {
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    @Override
    public RegisterResponse registerUser(RegisterRequest request) {
        // Automatically set lastLogin to current time if not provided
        LocalDateTime lastLogin = request.getLastLogin() != null ? request.getLastLogin() : LocalDateTime.now();

        // Hash the password before saving
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        UserEntity userEntity = UserEntity.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(hashedPassword)
                .lastLogin(lastLogin)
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
