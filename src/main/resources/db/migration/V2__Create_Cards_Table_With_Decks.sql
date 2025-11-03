-- Create cards table with deck support
CREATE TABLE cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    deck_id INT NOT NULL,
    card_text VARCHAR(255) NOT NULL,
    INDEX idx_deck_id (deck_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add deck_id column to games table (nullable, because not all games utilize card tiles)
ALTER TABLE games ADD COLUMN deck_id INT NULL;

-- Insert Deck 1 cards
INSERT INTO cards (deck_id, card_text) VALUES
    (1, 'drink water'),
    (1, 'eat a banana'),
    (1, 'jump off a bridge'),
    (1, 'torture a small cat'),
    (1, 'do 10 squats');

-- Insert Deck 2 cards (Monopoly themed)
INSERT INTO cards (deck_id, card_text) VALUES
    (2, 'Advance to Go. Collect $200'),
    (2, 'Bank error in your favor. Collect $75'),
    (2, 'Pay hospital fees of $100'),
    (2, 'Get out of jail free'),
    (2, 'Go to jail. Move directly to jail');

-- Insert Deck 3 cards (Game of Life themed)
INSERT INTO cards (deck_id, card_text) VALUES
    (3, 'Graduate from college. Collect $40,000'),
    (3, 'Get married. Collect wedding gifts'),
    (3, 'Have a baby. Pay $5,000'),
    (3, 'Buy a house. Pay $200,000'),
    (3, 'Retire. Collect retirement bonus');

