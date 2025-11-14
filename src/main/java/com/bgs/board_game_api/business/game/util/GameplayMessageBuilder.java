package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.common.enums.TileActionType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameplayMessageBuilder {

    public String buildPositionProgressionMessage(List<Integer> positions, String cardMessage) {
        if (positions == null || positions.isEmpty()) {
            return "Moved";
        }

        // If only one position or no progression, return simple message
        if (positions.size() == 1) {
            String baseMessage = "Moved to Tile " + positions.getFirst();
            if (cardMessage != null && !cardMessage.isEmpty()) {
                return baseMessage + " - Card: " + cardMessage;
            }
            return baseMessage;
        }

        // Build progression message: "Moved to Tile 1 > Moved to Tile 4"
        StringBuilder message = new StringBuilder();
        for (int i = 0; i < positions.size(); i++) {
            if (i > 0) {
                message.append(" > ");
            }
            message.append("Moved to Tile ").append(positions.get(i));
        }

        // Append card message if present
        if (cardMessage != null && !cardMessage.isEmpty()) {
            message.append(" - Card: ").append(cardMessage);
        }

        return message.toString();
    }
}
