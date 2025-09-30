package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.business.interfaces.user.GetUserUseCase;
import com.bgs.board_game_api.domain.user.UserData;
import com.bgs.board_game_api.exception.UserNotFoundException;
import com.bgs.board_game_api.persistence.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class GetUserUseCaseImpl implements GetUserUseCase {
    private UserRepository userRepository;

    @Override
    public UserData getUser(long userId) {
        return userRepository.findById(userId)
                .map(UserDataConverter::convert)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
