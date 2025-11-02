package com.bgs.board_game_api.dto.util;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetadataListDto {

    @JsonSetter(nulls = Nulls.SKIP)
    private String type;

    @JsonSetter(nulls = Nulls.SKIP)
    private List<MetadataDto> metadata;

}
