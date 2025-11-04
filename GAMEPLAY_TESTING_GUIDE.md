# Gameplay Testing Guide

Manual testing guide for the gameplay flow: Roll Dice → Move Player → Resolve Action.

## Prerequisites

- Server running on `http://localhost:8081`
- Database with initial schema
- JWT tokens for at least 2 users

## Setup

### 1. Register Users
```bash
POST http://localhost:8081/auth/register
Content-Type: application/json

{
  "username": "playerA",
  "email": "playera@test.com",
  "password": "password123"
}
```

### 2. Login
```bash
POST http://localhost:8081/auth/login
Content-Type: application/json

{
  "email": "playera@test.com",
  "password": "password123"
}
```
Save `accessToken` from response.

### 3. Create Game
```bash
POST http://localhost:8081/games
Authorization: Bearer TOKEN_A
Content-Type: application/json

{
  "gameName": "Test Game",
  "gameDescription": "Test game",
  "diceType": "D6",
  "deckId": 1,
  "tiles": [
    {"position": 0, "actionType": "DEFAULT", "actionValue": null},
    {"position": 1, "actionType": "DRAW_CARD", "actionValue": null},
    {"position": 2, "actionType": "MOVE_FORWARD", "actionValue": 2},
    {"position": 3, "actionType": "TELEPORT", "actionValue": 5},
    {"position": 4, "actionType": "ROLL_AGAIN", "actionValue": null},
    {"position": 5, "actionType": "DEFAULT", "actionValue": null}
  ]
}
```

### 4. Create Session
```bash
POST http://localhost:8081/sessions
Authorization: Bearer TOKEN_A
Content-Type: application/json

{
  "gameId": 1,
  "sessionName": "Test Session",
  "minPlayers": 2,
  "maxPlayers": 4
}
```

### 5. Join Session (Player B)
```bash
POST http://localhost:8081/sessions/{sessionId}/join
Authorization: Bearer TOKEN_B
```

### 6. Randomize Turn Order (Host - Player A)
```bash
PUT http://localhost:8081/sessions/{sessionId}/randomize-turn-order
Authorization: Bearer TOKEN_A
```

### 7. Start Session (Host - Player A)
```bash
POST http://localhost:8081/sessions/{sessionId}/start
Authorization: Bearer TOKEN_A
```

Expected initial state: `gamePhase: "ROLLING"`, `currentTurnNumber: 1`

## Gameplay Flow

### Get Game State
```bash
GET http://localhost:8081/gameplay/{sessionId}/state
Authorization: Bearer TOKEN_A
```

### Roll Dice
```bash
POST http://localhost:8081/gameplay/{sessionId}/roll
Authorization: Bearer TOKEN_A
```
Expected: `gamePhase` changes to `"MOVING"`, `currentDiceRoll` set (1-6)

### Move Player
```bash
POST http://localhost:8081/gameplay/{sessionId}/move
Authorization: Bearer TOKEN_A
```
Expected: Player moves, `gamePhase` becomes `"ACTION_RESOLVING"` (special tile) or `"ROLLING"` (default tile)

### Resolve Action (if `gamePhase` = `"ACTION_RESOLVING"`)
```bash
POST http://localhost:8081/gameplay/{sessionId}/resolve-action
Authorization: Bearer TOKEN_A
```

## Tile Actions

- **DEFAULT**: Turn advances automatically
- **DRAW_CARD**: Draws a card, turn advances
- **MOVE_FORWARD**: Moves player forward by action value
- **TELEPORT**: Teleports player to target position
- **ROLL_AGAIN**: Same player's turn continues

## Error Cases

- Rolling out of turn → 400/403
- Moving without rolling → 400
- Resolving action when not needed → 400
- Actions after game finished → 400

## Integration Tests

See `GameplayFlowIntegrationTest.java` for automated end-to-end testing.
