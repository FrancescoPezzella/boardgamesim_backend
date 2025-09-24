package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.UserEntity;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class FakeUserRepositoryImpl implements UserRepository {
    private static long NEXT_ID = 1;
    private final List<UserEntity> users;
    LocalDateTime currentTime =  LocalDateTime.now();

    public FakeUserRepositoryImpl() {
        this.users = new ArrayList<>();
        // Test Data (temporary)
        this.users.add(UserEntity.builder()
                .id(1L)
                .username("John Doe")
                .email("johndoe@gmail.com")
                .password("password1")
                .lastLogin(currentTime)
                .build());
        NEXT_ID++;
        this.users.add(UserEntity.builder()
                .id(2L)
                .username("Jane Smith")
                .email("janesmith@gmail.com")
                .password("password2")
                .lastLogin(currentTime)
                .build());
        NEXT_ID++;
    }

    @Override
    public Optional<UserEntity> findById(Long id) {
        return this.users.stream()
                .filter(user -> user.getId().equals(id))
                .findFirst();
    }

    @Override
    public Optional<UserEntity> findByUsername(String username) {
        return this.users.stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst();
    }

    @Override
    public Optional<UserEntity> findByEmail(String email) {
        return this.users.stream()
                .filter(user -> user.getEmail().equals(email))
                .findFirst();
    }

    @Override
    public List<UserEntity> findAll() {
        return Collections.unmodifiableList(this.users);
    }

    @Override
    public UserEntity save(UserEntity user) {
        if (user.getId() == null) {
            user.setId(NEXT_ID++);
            this.users.add(user);
        } else {
            // Update existing user
            this.users.removeIf(u -> u.getId().equals(user.getId()));
            this.users.add(user);
        }
        return user;
    }

    @Override
    public void deleteById(Long id) {
        this.users.removeIf(user -> user.getId().equals(id));
    }

    @Override
    public long count() { return this.users.size(); }

    @Override
    public boolean existsById(Long id) {
        return this.users.stream()
                .anyMatch(user -> user.getId().equals(id));
    }

}
