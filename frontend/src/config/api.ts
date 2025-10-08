import type {
  RegisterRequest,
  RegisterResponse,
  LoginRequest,
  LoginResponse,
  LogoutRequest,
  CreateGameRequest,
  CreateGameResponse,
  GameData,
  GetAllGamesResponse,
  ApiError
} from '../types/api';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8081';

export const API_ENDPOINTS = {
  REGISTER: `${API_BASE_URL}/auth/register`,
  LOGIN: `${API_BASE_URL}/auth/login`,
  LOGOUT: `${API_BASE_URL}/auth/logout`,
  GAMES: `${API_BASE_URL}/games`,
} as const;

// Helper function
function getAuthHeaders(): HeadersInit {
  const token = localStorage.getItem('accessToken');
  return {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
    ...(token && { 'Authorization': `Bearer ${token}` }),
  };
}

// API Helper Functions
export const apiClient = {
  async register(data: RegisterRequest): Promise<RegisterResponse> {
    const response = await fetch(API_ENDPOINTS.REGISTER, {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify(data),
    });

    if (!response.ok) {
      const errorData: ApiError = await response.json();
      throw new Error(errorData.message || `Registration failed: ${response.statusText}`);
    }

    return response.json();
  },

  async login(data: LoginRequest): Promise<LoginResponse> {
    const response = await fetch(API_ENDPOINTS.LOGIN, {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify(data),
    });

    if (!response.ok) {
      const errorData: ApiError = await response.json();
      throw new Error(errorData.message || `Login failed: ${response.statusText}`);
    }

    return response.json();
  },

  async logout(data: LogoutRequest): Promise<void> {
    const response = await fetch(API_ENDPOINTS.LOGOUT, {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify(data),
    });

    if (!response.ok) {
      const errorData: ApiError = await response.json();
      throw new Error(errorData.message || `Logout failed: ${response.statusText}`);
    }
  },

  async createGame(data: CreateGameRequest): Promise<CreateGameResponse> {
    const response = await fetch(API_ENDPOINTS.GAMES, {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify(data),
    });

    if (!response.ok) {
      const errorData: ApiError = await response.json();
      throw new Error(errorData.message || `Game creation failed: ${response.statusText}`);
    }

    return response.json();
  },

  async getGame(gameId: number): Promise<GameData> {
    const response = await fetch(`${API_ENDPOINTS.GAMES}/${gameId}`, {
      method: 'GET',
      headers: getAuthHeaders(),
    });

    if (!response.ok) {
      const errorData: ApiError = await response.json();
      throw new Error(errorData.message || `Failed to get game: ${response.statusText}`);
    }

    return response.json();
  },

  async getAllGames(): Promise<GetAllGamesResponse> {
    const response = await fetch(API_ENDPOINTS.GAMES, {
      method: 'GET',
      headers: getAuthHeaders(),
    });

    if (!response.ok) {
      const errorData: ApiError = await response.json();
      throw new Error(errorData.message || `Failed to get games: ${response.statusText}`);
    }

    return response.json();
  },
};

export { API_BASE_URL };
