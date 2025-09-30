package com.bgs.board_game_api.business.implementation.user;

import com.bgs.board_game_api.business.interfaces.user.GetAllUsersUseCase;
import com.bgs.board_game_api.domain.user.GetAllUsersRequest;
import com.bgs.board_game_api.domain.user.GetAllUsersResponse;
import com.bgs.board_game_api.domain.user.UserData;
import com.bgs.board_game_api.persistence.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class GetAllUsersUseCaseImpl implements GetAllUsersUseCase {
    private UserRepository userRepository;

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
}
