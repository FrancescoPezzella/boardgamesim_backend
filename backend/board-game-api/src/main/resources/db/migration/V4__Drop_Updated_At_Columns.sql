-- Drop updated_at columns from users and games tables
-- These columns were manually removed and this migration ensures consistency across all environments

-- Drop updated_at from users table if it exists
SET @exist_users := (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'boardgame_db' AND TABLE_NAME = 'users' AND COLUMN_NAME = 'updated_at');
SET @sqlstmt_users := IF(@exist_users > 0, 'ALTER TABLE users DROP COLUMN updated_at', 'SELECT ''Column users.updated_at does not exist''');
PREPARE stmt_users FROM @sqlstmt_users;
EXECUTE stmt_users;
DEALLOCATE PREPARE stmt_users;

-- Drop updated_at from games table if it exists
SET @exist_games := (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'boardgame_db' AND TABLE_NAME = 'games' AND COLUMN_NAME = 'updated_at');
SET @sqlstmt_games := IF(@exist_games > 0, 'ALTER TABLE games DROP COLUMN updated_at', 'SELECT ''Column games.updated_at does not exist''');
PREPARE stmt_games FROM @sqlstmt_games;
EXECUTE stmt_games;
DEALLOCATE PREPARE stmt_games;

