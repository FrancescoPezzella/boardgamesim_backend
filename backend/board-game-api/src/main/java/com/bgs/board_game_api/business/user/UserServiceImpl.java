package com.bgs.board_game_api.business.user;

import com.bgs.board_game_api.domain.userDTO.*;
import com.bgs.board_game_api.common.exception.AuthenticationFailedException;
import com.bgs.board_game_api.common.exception.UserAlreadyExistsException;
import com.bgs.board_game_api.common.exception.UserNotFoundException;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import com.bgs.board_game_api.common.security.JwtTokenProvider;
import com.bgs.board_game_api.common.util.SecurityUtils;
import com.bgs.board_game_api.common.util.UserValidationUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@AllArgsConstructor
public class UserServiceImpl implements UserService, UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserValidationUtils userValidationUtils;
    private final SecurityUtils securityUtils;

    // Get user implementations
    @Override
    public UserData getUser(long userId) {
        return userRepository.findById(userId)
                .map(UserDataConverter::convert)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    @Override
    public GetAllUsersResponse getUsers(GetAllUsersRequest request) {
        List<UserData> users = userRepository.findAll()
                .stream()
                .map(UserDataConverter::convert)
                .collect(Collectors.toList());

        return GetAllUsersResponse.builder()
                .users(users)
                .totalCount(users.size())
                .build();
    }

    // Create account, log in and log out
    @Override
    @Transactional
    public RegisterResponse registerUser(RegisterRequest request) {
        // Input validation
        userValidationUtils.validateRegistrationRequest(request);

        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already taken");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        // Validate password strength
        userValidationUtils.validatePasswordStrength(request.getPassword());

        // Hash the password before saving
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        UserEntity userEntity = UserEntity.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(hashedPassword)
                .lastLogin(null)
                .build();

        UserEntity savedUser = userRepository.save(userEntity);

        log.info("User registered successfully: {}", savedUser.getUsername());

        return RegisterResponse.builder()
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .lastLogin(savedUser.getLastLogin())
                .message("User successfully registered")
                .build();
    }

    @Override
    @Transactional
    public LogInResponse loginUser(LogInRequest request) {
        String email = request.getEmail();

        // Input validation
        userValidationUtils.validateLoginRequest(request);

        // Check for account lockout
        securityUtils.checkAccountLockout(email);

        try {
            log.info("Attempting login for email: {}", email);

            // Get user from database and validate credentials
            UserEntity user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new AuthenticationFailedException("User not found"));

            // Validate password directly
            UserDetails userDetails = loadUserByUsername(email);
            if (!passwordEncoder.matches(request.getPassword(), userDetails.getPassword())) {
                throw new BadCredentialsException("Invalid credentials");
            }

            // Reset login attempts on successful login
            securityUtils.resetLoginAttempts(email);

            // Update last login time
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);

            log.info("User {} authenticated successfully", user.getUsername());

            // Generate tokens
            String accessToken = jwtTokenProvider.generateAccessToken(user);
            String refreshToken = jwtTokenProvider.generateRefreshToken(user);

            return LogInResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtTokenProvider.getAccessTokenExpirationTime())
                    .user(LogInResponse.UserInfo.builder()
                            .id(user.getId())
                            .email(user.getEmail())
                            .username(user.getUsername())
                            .build())
                    .build();

        } catch (BadCredentialsException e) {
            securityUtils.handleFailedLogin(email);
            log.warn("Authentication failed for email: {}", email);
            throw new AuthenticationFailedException("Invalid credentials");
        }
    }

    @Override
    public void logoutUser(LogOutRequest request) {
        // Validate the token
        if (!jwtTokenProvider.validateToken(request.getAccessToken())) {
            throw new AuthenticationFailedException("Invalid token");
        }

        log.info("User logged out successfully");
    }

    @Override
    public void deleteUser(long userId) {
        this.userRepository.deleteById(userId);
    }

    @Override
    public void updateUsername(UpdateUsernameRequest request) {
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

    @Override
    @Transactional
    public void updateUserEmail(UpdateUserEmailRequest request) {
        // Input validation
        userValidationUtils.validateEmailUpdateRequest(request);

        // Check if user exists
        UserEntity existingUser = userRepository.findById(request.getId())
                .orElseThrow(() -> new UserNotFoundException(request.getId()));

        // Check if the new email is already in use by another user
        if (userRepository.existsByEmail(request.getEmail()) &&
                !existingUser.getEmail().equals(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        // Update email
        existingUser.setEmail(request.getEmail());
        userRepository.save(existingUser);

        log.info("Email updated for user ID: {}", request.getId());
    }

    @Override
    @Transactional
    public void updateUserPassword(UpdateUserPasswordRequest request) {
        // Input validation
        userValidationUtils.validatePasswordUpdateRequest(request);

        // Check if user exists
        UserEntity existingUser = userRepository.findById(request.getId())
                .orElseThrow(() -> new UserNotFoundException(request.getId()));

        // Verify the current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), existingUser.getPassword())) {
            throw new AuthenticationFailedException("Current password is incorrect");
        }

        // Validate new password strength
        userValidationUtils.validatePasswordStrength(request.getNewPassword());

        // Hash the new password before storing
        String hashedNewPassword = passwordEncoder.encode(request.getNewPassword());

        // Update password
        existingUser.setPassword(hashedNewPassword);
        userRepository.save(existingUser);

        log.info("Password updated for user ID: {}", request.getId());
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new User(
                user.getEmail(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));
    }

}
