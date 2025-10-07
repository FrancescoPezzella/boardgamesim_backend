# V2 Create Game Tiles Table and update Games Migration

USE boardgame_db;

-- Add win_condition_type column to games table
ALTER TABLE games
    ADD COLUMN win_condition_type VARCHAR(50) NOT NULL DEFAULT 'REACH_END';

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
);

-- Create indexes for better performance
CREATE INDEX idx_game_tiles_game_id ON game_tiles(game_id);
CREATE INDEX idx_game_tiles_position ON game_tiles(position);
CREATE INDEX idx_game_tiles_action_type ON game_tiles(action_type);
CREATE INDEX idx_games_win_condition ON games(win_condition_type);