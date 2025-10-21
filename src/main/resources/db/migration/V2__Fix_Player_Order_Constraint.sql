-- Fix the unique constraint to allow multiple NULL values but prevent duplicate non-NULL values
ALTER TABLE game_session_players DROP CONSTRAINT uk_game_session_players_session_order;

-- Create a unique constraint that works with NULL values properly
-- MySQL treats NULL values specially in unique constraints - multiple NULLs are allowed
ALTER TABLE game_session_players 
ADD CONSTRAINT uk_game_session_players_session_order 
UNIQUE (session_id, player_order);
