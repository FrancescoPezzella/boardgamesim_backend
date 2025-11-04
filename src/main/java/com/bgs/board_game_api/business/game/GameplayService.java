package com.bgs.board_game_api.business.game;

import com.bgs.board_game_api.dto.gameplay.*;

public interface GameplayService {
    
    RollDiceResponse rollDice(long sessionId);
    
    MovePlayerResponse movePlayer(long sessionId);
    
    ResolveActionResponse resolveAction(long sessionId);
    
    GameStateDto getGameState(long sessionId);
    
}
