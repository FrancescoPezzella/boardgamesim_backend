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
    refreshToken: string;
    tokenType: string;
    expiresIn: number; // in seconds
    user: UserInfo;
}

export interface UserInfo {
    id: number;
    username: string;
    email: string;
}

export interface LogoutRequest {
    refreshToken: string;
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
    creatorId: number;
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

// Error response from backend
export interface ApiError {
    message: string;
    error?: string;
    status?: number;
}
