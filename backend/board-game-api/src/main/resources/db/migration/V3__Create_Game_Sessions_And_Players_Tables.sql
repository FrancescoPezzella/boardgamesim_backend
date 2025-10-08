# V3 Create Game Sessions and Game Session Players Tables

USE boardgame_db;

-- Create game_sessions table
CREATE TABLE game_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    game_id BIGINT NOT NULL,
    host_user_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'WAITING_FOR_PLAYERS',
    current_turn_user_id BIGINT NULL,
    turn_number INT NOT NULL DEFAULT 1,
    max_players INT NULL,
    winner_user_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL,
    ended_at TIMESTAMP NULL,

    -- Foreign key constraints
    CONSTRAINT fk_game_sessions_game_id
        FOREIGN KEY (game_id) REFERENCES games(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_game_sessions_host_user_id
        FOREIGN KEY (host_user_id) REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_game_sessions_current_turn_user_id
        FOREIGN KEY (current_turn_user_id) REFERENCES users(id)
        ON DELETE SET NULL,

    CONSTRAINT fk_game_sessions_winner_user_id
        FOREIGN KEY (winner_user_id) REFERENCES users(id)
        ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create indexes for game_sessions
CREATE INDEX idx_game_sessions_game_id ON game_sessions(game_id);
CREATE INDEX idx_game_sessions_host_user_id ON game_sessions(host_user_id);
CREATE INDEX idx_game_sessions_status ON game_sessions(status);
CREATE INDEX idx_game_sessions_current_turn_user_id ON game_sessions(current_turn_user_id);
CREATE INDEX idx_game_sessions_created_at ON game_sessions(created_at);

-- Create game_session_players table
CREATE TABLE game_session_players (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    current_tile_position INT NOT NULL DEFAULT 0,
    player_order INT NOT NULL,
    placement INT NULL,

    -- Foreign key constraints
    CONSTRAINT fk_game_session_players_session_id
        FOREIGN KEY (session_id) REFERENCES game_sessions(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_game_session_players_user_id
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE,

    -- Unique constraint: a user can only be in a session once
    CONSTRAINT uk_game_session_players_session_user
        UNIQUE (session_id, user_id),

    -- Unique constraint: player_order must be unique within a session
    CONSTRAINT uk_game_session_players_session_order
        UNIQUE (session_id, player_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create indexes for game_session_players
CREATE INDEX idx_game_session_players_session_id ON game_session_players(session_id);
CREATE INDEX idx_game_session_players_user_id ON game_session_players(user_id);
CREATE INDEX idx_game_session_players_player_order ON game_session_players(player_order);
CREATE INDEX idx_game_session_players_placement ON game_session_players(placement);

