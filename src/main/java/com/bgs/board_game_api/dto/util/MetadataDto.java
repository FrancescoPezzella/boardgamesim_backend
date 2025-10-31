package com.bgs.board_game_api.dto.util;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetadataDto {

    @JsonSetter(nulls = Nulls.SKIP)
    private String paramKey;

    @JsonSetter(nulls = Nulls.SKIP)
    private String paramValue;

    @JsonSetter(nulls = Nulls.SKIP)
    private String description;

    @JsonSetter(nulls = Nulls.SKIP)
    private String color;

    @JsonSetter(nulls = Nulls.SKIP)
    private String icon;

    @JsonSetter(nulls = Nulls.SKIP)
    private Boolean needsValue;

}
