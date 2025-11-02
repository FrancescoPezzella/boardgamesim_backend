package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.util.MetadataService;
import com.bgs.board_game_api.dto.util.MetadataListDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "/api/v1/metadata", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class MetadataController {

    private final MetadataService metadataService;

    @GetMapping("/get-metadata")
    public ResponseEntity<List<MetadataListDto>> getMetadata() {
        List<MetadataListDto> metadata = metadataService.getMetadata();
        return ResponseEntity.ok(metadata);
    }

}
