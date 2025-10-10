// API Request/Response Types

export interface RegisterRequest {
    username: string;
    email: string;
    password: string;
}

export interface RegisterResponse {
    userId: number;
    username: string;
    email: string;
    lastLogin: string;
    message: string;
}

export interface LoginRequest {
    email: string;
    password: string;
}

export interface LoginResponse {
    accessToken: string;
    tokenType: string;
    expiresIn: number; // in seconds (7 days)
    user: UserInfo;
}

export interface UserInfo {
    id: number;
    username: string;
    email: string;
}

// Game-related types
export type TileActionType =
    | 'DEFAULT'
    | 'MOVE_FORWARD'
    | 'MOVE_BACK'
    | 'SKIP_TURN'
    | 'DRAW_CARD'
    | 'ROLL_AGAIN'
    | 'TELEPORT'
    | 'BACK_TO_BEGINNING';

export interface GameTileDTO {
    position: number;
    actionType: TileActionType;
    actionValue?: number;
}

export interface CreateGameRequest {
    gameName: string;
    gameDescription: string;
    tiles: GameTileDTO[];
}

export interface CreateGameResponse {
    gameId: number;
    gameName: string;
    gameDescription: string;
    creatorId: number;
    createdAt: string;
    message: string;
}

export interface GameData {
    gameId: number;
    gameName: string;
    gameDescription: string;
    creatorId: number;
    tiles: GameTileDTO[];
}

export interface GetAllGamesResponse {
    games: GameData[];
    totalCount: number;
}

// Session-related types
export type GameStatus = 'NOT_STARTED' | 'IN_PROGRESS' | 'FINISHED';

export interface SessionPlayerData {
    userId: number;
    username: string;
    playerOrder: number | null;
    currentTilePosition: number;
    placement: number | null;
}

export interface SessionData {
    sessionId: number;
    sessionName: string;
    gameId: number;
    gameName: string;
    hostUserId: number;
    hostUsername: string;
    status: GameStatus;
    turnNumber: number;
    currentTurnUserId: number | null;
    currentTurnUsername: string | null;
    minPlayers: number;
    maxPlayers: number;
    currentPlayerCount: number;
    winnerUserId: number | null;
    winnerUsername: string | null;
    createdAt: string;
    startedAt: string | null;
    endedAt: string | null;
    players: SessionPlayerData[];
}

export interface CreateSessionRequest {
    gameId: number;
    sessionName: string;
    minPlayers: number;
    maxPlayers: number;
}

export interface CreateSessionResponse {
    sessionId: number;
    sessionName: string;
    gameId: number;
    gameName: string;
    hostUserId: number;
    minPlayers: number;
    maxPlayers: number;
    createdAt: string;
    message: string;
}

export interface JoinSessionResponse {
    sessionId: number;
    currentPlayerCount: number;
    message: string;
}

// Error response from backend
export interface ApiError {
    message: string;
    error?: string;
    status?: number;
}
