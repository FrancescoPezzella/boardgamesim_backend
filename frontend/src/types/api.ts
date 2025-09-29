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
    password: string;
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

// Error response from backend
export interface ApiError {
    message: string;
    error?: string;
    status?: number;
}
