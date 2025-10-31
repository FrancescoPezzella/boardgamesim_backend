package com.bgs.board_game_api.business.util;

import com.bgs.board_game_api.dto.util.MetadataListDto;

import java.util.List;

public interface MetadataService {

    List<MetadataListDto> getMetadata();

}
