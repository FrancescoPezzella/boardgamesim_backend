package com.bgs.board_game_api.business.user;

import com.bgs.board_game_api.common.exception.AuthenticationFailedException;
import com.bgs.board_game_api.common.exception.UserAlreadyExistsException;
import com.bgs.board_game_api.common.exception.UserNotFoundException;
import com.bgs.board_game_api.dto.user.*;
import com.bgs.board_game_api.mapper.UserMapper;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import com.bgs.board_game_api.common.security.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@AllArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final LoginRateLimiter loginRateLimiter;

    private static final String USER_NOT_FOUND = "User not found";

    // Get user implementations
    @Override
    public UserDto getUser(long userId) {
        return userRepository.findById(userId)
                .map(UserMapper::toDto)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    @Override
    public GetAllUsersResponse getUsers() {
        List<UserDto> users = userRepository.findAll()
                .stream()
                .map(UserMapper::toDto)
                .toList();

        return GetAllUsersResponse.builder()
                .users(users)
                .totalCount(users.size())
                .build();
    }

    // Create account, log in and log out
    @Override
    @Transactional
    public RegisterResponse registerUser(RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username", "taken");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email", "registered");
        }

        // Hash the password before saving
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        UserEntity userEntity = UserEntity.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(hashedPassword)
                .hasAgreedToTermsOfService(request.getHasAgreedToTermsOfService())
                .lastLogin(null)
                .build();

        UserEntity savedUser = userRepository.save(userEntity);

        UserDto userDto = UserDto.builder()
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .hasAgreedToTermsOfService(savedUser.getHasAgreedToTermsOfService())
                .lastLogin(savedUser.getLastLogin())
                .build();

        return RegisterResponse.builder()
                .message("User successfully registered")
                .user(userDto)
                .build();
    }

    @Override
    @Transactional
    public LogInResponse loginUser(LogInRequest request) {
        String email = request.getEmail();

        // Check for account lockout
        loginRateLimiter.checkAccountLockout(email);

        try {
            // Get user from database and validate credentials
            UserEntity user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new AuthenticationFailedException(USER_NOT_FOUND));

            // Validate password directly
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BadCredentialsException("Invalid credentials");
            }

            // Reset login attempts on successful login
            loginRateLimiter.resetLoginAttempts(email);

            // Update last login time
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);

            // Generate token
            String accessToken = jwtTokenProvider.generateToken(user);

            return LogInResponse.builder()
                    .accessToken(accessToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtTokenProvider.getTokenExpirationTime())
                    .user(UserDto.builder()
                            .id(user.getId())
                            .email(user.getEmail())
                            .username(user.getUsername())
                            .lastLogin(user.getLastLogin())
                            .build())
                    .build();

        } catch (BadCredentialsException e) {
            loginRateLimiter.handleFailedLogin(email);
            log.warn("Authentication failed for email: {}", email);
            throw new AuthenticationFailedException("Invalid credentials");
        }
    }

    @Override
    public void updateUsername(UpdateUsernameRequest request) {
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity existingUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new AuthenticationFailedException(USER_NOT_FOUND));

        // Update only the username
        UserEntity updatedUser = UserEntity.builder()
                .id(existingUser.getId())
                .username(request.getUsername())
                .email(existingUser.getEmail())
                .password(existingUser.getPassword())
                .lastLogin(existingUser.getLastLogin())
                .build();

        userRepository.save(updatedUser);
    }

    @Override
    @Transactional
    public void updateUserEmail(UpdateUserEmailRequest request) {
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity existingUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new AuthenticationFailedException(USER_NOT_FOUND));

        // Check if the new email is already in use by another user
        if (userRepository.existsByEmail(request.getEmail()) &&
                !existingUser.getEmail().equals(request.getEmail())) {
            throw new UserAlreadyExistsException("Email", "registered");
        }

        // Update email
        existingUser.setEmail(request.getEmail());
        userRepository.save(existingUser);
    }

    @Override
    @Transactional
    public void updateUserPassword(UpdateUserPasswordRequest request) {
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity existingUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new AuthenticationFailedException(USER_NOT_FOUND));

        // Verify the current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), existingUser.getPassword())) {
            throw new AuthenticationFailedException("Current password is incorrect");
        }

        // Hash the new password before storing
        String hashedNewPassword = passwordEncoder.encode(request.getNewPassword());
        existingUser.setPassword(hashedNewPassword);
        userRepository.save(existingUser);
    }

    @Override
    public void deleteCurrentUser() {
        String currentUserEmail = GetUserEmail.getCurrentUserEmail();
        UserEntity existingUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new AuthenticationFailedException(USER_NOT_FOUND));
        this.userRepository.deleteById(existingUser.getId());
    }

}
