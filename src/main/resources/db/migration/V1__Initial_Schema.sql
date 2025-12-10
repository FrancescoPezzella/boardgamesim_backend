USE boardgame_db;

-- Create users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    last_login TIMESTAMP NULL,
    has_agreed_to_terms_of_service BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create decks table (must be created before games and cards that reference it)
CREATE TABLE decks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    deck_type VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    creator_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (creator_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_deck_type (deck_type),
    INDEX idx_creator (creator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create games table
CREATE TABLE games (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    game_name VARCHAR(100) NOT NULL,
    description TEXT,
    creator_id BIGINT NOT NULL,
    win_condition_type VARCHAR(50) NOT NULL DEFAULT 'REACH_END',
    dice_type VARCHAR(25) NOT NULL DEFAULT 'D6',
    deck_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (creator_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (deck_id) REFERENCES decks(id) ON DELETE SET NULL,
    INDEX idx_creator (creator_id),
    INDEX idx_games_win_condition (win_condition_type),
    INDEX idx_deck_id (deck_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create game_tiles table
CREATE TABLE game_tiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    game_id BIGINT NOT NULL,
    position INT NOT NULL,
    action_type VARCHAR(50) NOT NULL,
    action_value INT NULL,

    -- Foreign key constraint
    CONSTRAINT fk_game_tiles_game_id
        FOREIGN KEY (game_id) REFERENCES games(id)
        ON DELETE CASCADE,

    -- Unique constraint to prevent duplicate positions in the same game
    CONSTRAINT uk_game_tiles_game_position
        UNIQUE (game_id, position)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create indexes for game_tiles
CREATE INDEX idx_game_tiles_game_id ON game_tiles(game_id);
CREATE INDEX idx_game_tiles_position ON game_tiles(position);
CREATE INDEX idx_game_tiles_action_type ON game_tiles(action_type);

-- Create game_sessions table
CREATE TABLE game_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    game_id BIGINT NOT NULL,
    host_user_id BIGINT NOT NULL,
    session_name VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'NOT_STARTED',
    min_players INT NOT NULL,
    max_players INT NOT NULL,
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

    CONSTRAINT fk_game_sessions_winner_user_id
        FOREIGN KEY (winner_user_id) REFERENCES users(id)
        ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create indexes for game_sessions
CREATE INDEX idx_game_sessions_game_id ON game_sessions(game_id);
CREATE INDEX idx_game_sessions_host_user_id ON game_sessions(host_user_id);
CREATE INDEX idx_game_sessions_status ON game_sessions(status);
CREATE INDEX idx_game_sessions_created_at ON game_sessions(created_at);

-- Create game_session_players table
CREATE TABLE game_session_players (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    current_tile_position INT NULL,
    player_order INT NULL,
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

    -- Unique constraint: player_order must be unique within a session (when not null)
    CONSTRAINT uk_game_session_players_session_order
        UNIQUE (session_id, player_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create indexes for game_session_players
CREATE INDEX idx_game_session_players_session_id ON game_session_players(session_id);
CREATE INDEX idx_game_session_players_user_id ON game_session_players(user_id);
CREATE INDEX idx_game_session_players_player_order ON game_session_players(player_order);
CREATE INDEX idx_game_session_players_placement ON game_session_players(placement);

-- Create game_states table
CREATE TABLE game_states (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    current_turn_player_id BIGINT NULL,
    current_turn_number INT NOT NULL DEFAULT 1,
    game_phase VARCHAR(50) NULL,
    pending_action_value INT NULL,
    current_dice_roll INT NULL,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Foreign key constraints
    CONSTRAINT fk_game_states_session_id
        FOREIGN KEY (session_id) REFERENCES game_sessions(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_game_states_current_turn_player_id
        FOREIGN KEY (current_turn_player_id) REFERENCES game_session_players(id)
        ON DELETE SET NULL,

    -- Unique constraint: one game state per session
    CONSTRAINT uk_game_states_session_id
        UNIQUE (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create indexes for game_states
CREATE INDEX idx_game_states_session_id ON game_states(session_id);
CREATE INDEX idx_game_states_current_turn_player_id ON game_states(current_turn_player_id);
CREATE INDEX idx_game_states_game_phase ON game_states(game_phase);

-- Create cards table with deck support
CREATE TABLE cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    deck_id BIGINT NOT NULL,
    card_text VARCHAR(255) NOT NULL,
    FOREIGN KEY (deck_id) REFERENCES decks(id) ON DELETE CASCADE,
    INDEX idx_deck_id (deck_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create drawn_cards table to track which cards have been drawn per session
CREATE TABLE drawn_cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    card_id BIGINT NOT NULL,
    drawn_at DATETIME NOT NULL,
    UNIQUE KEY uk_session_card (session_id, card_id),
    FOREIGN KEY (session_id) REFERENCES game_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (card_id) REFERENCES cards(id) ON DELETE CASCADE,
    INDEX idx_session_id (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert predefined decks
INSERT INTO decks (deck_type, display_name, creator_id, created_at) VALUES
    ('CUSTOM_DECK', 'Custom Deck', NULL, CURRENT_TIMESTAMP),
    ('MONOPOLY_DECK', 'Monopoly Deck', NULL, CURRENT_TIMESTAMP),
    ('GAME_OF_LIFE_DECK', 'Game of Life Deck', NULL, CURRENT_TIMESTAMP);

-- Insert Deck 1 cards (CUSTOM_DECK)
INSERT INTO cards (deck_id, card_text) VALUES
    (1, 'drink water'),
    (1, 'eat a banana'),
    (1, 'jump off a bridge'),
    (1, 'torture a small cat'),
    (1, 'do 10 squats');

-- Insert Deck 2 cards (MONOPOLY_DECK)
INSERT INTO cards (deck_id, card_text) VALUES
    (2, 'Advance to Go. Collect $200'),
    (2, 'Bank error in your favor. Collect $75'),
    (2, 'Pay hospital fees of $100'),
    (2, 'Get out of jail free'),
    (2, 'Go to jail. Move directly to jail');

-- Insert Deck 3 cards (GAME_OF_LIFE_DECK)
INSERT INTO cards (deck_id, card_text) VALUES
    (3, 'Graduate from college. Collect $40,000'),
    (3, 'Get married. Collect wedding gifts'),
    (3, 'Have a baby. Pay $5,000'),
    (3, 'Buy a house. Pay $200,000'),
    (3, 'Retire. Collect retirement bonus');