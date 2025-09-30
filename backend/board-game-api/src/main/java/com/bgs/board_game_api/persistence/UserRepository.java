package com.bgs.board_game_api.persistence;

import com.bgs.board_game_api.persistence.entity.UserEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository {
    Optional<UserEntity> findById(Long id);
    Optional<UserEntity> findByUsername(String username);
    Optional<UserEntity> findByEmail(String email);
    List<UserEntity> findAll();
    UserEntity save(UserEntity user);
    void deleteById(Long id);
    long count();
    boolean existsById(Long id);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
