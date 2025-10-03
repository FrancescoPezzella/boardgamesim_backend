package com.bgs.board_game_api.business.user;

import com.bgs.board_game_api.domain.userDTO.*;
import com.bgs.board_game_api.exception.AuthenticationFailedException;
import com.bgs.board_game_api.exception.UserAlreadyExistsException;
import com.bgs.board_game_api.exception.UserNotFoundException;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import com.bgs.board_game_api.security.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserServiceImpl implements UserService, UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final ApplicationContext applicationContext;

    //test

    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider, ApplicationContext applicationContext) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.applicationContext = applicationContext;
    }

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

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new User(
                user.getEmail(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));
    }

    // Create account, log in and log out
    @Override
    public RegisterResponse registerUser(RegisterRequest request) {

        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already taken");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        // Hash the password before saving
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        UserEntity userEntity = UserEntity.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(hashedPassword)
                .lastLogin(LocalDateTime.now())
                .build();

        UserEntity savedUser = userRepository.save(userEntity);

        return RegisterResponse.builder()
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .lastLogin(savedUser.getLastLogin())
                .message("User successfully registered")
                .build();
    }

    @Override
    public LogInResponse loginUser(LogInRequest request) {
        try {
            log.debug("Attempting login for email: {}", request.getEmail());

            // Authenticate user credentials
            AuthenticationManager authenticationManager = applicationContext.getBean(AuthenticationManager.class);
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()));

            // Check if user exists
            UserEntity user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("Invalid credentials"));

            log.debug("User found: {}", user.getUsername());

            log.debug("User {} authenticated successfully", user.getUsername());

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

        } catch (AuthenticationException e) {
            log.warn("Authentication failed for email: {}", request.getEmail());
            throw new AuthenticationFailedException("Invalid credentials");
        }
    }

    @Override
    public void logoutUser(LogOutRequest request) {
        // Validate the token - if invalid, let the security filter handle it
        if (!jwtTokenProvider.validateToken(request.getAccessToken())) {
            throw new IllegalArgumentException("Invalid token");
        }
        // Logout is successful if no exception is thrown
    }

    @Override
    public void deleteUser(long userId) {
        this.userRepository.deleteById(userId);
    }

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
