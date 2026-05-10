-- Create the reclaim_hub database and items table
CREATE DATABASE IF NOT EXISTS reclaim_hub;
USE reclaim_hub;

-- Create items table
CREATE TABLE IF NOT EXISTS items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    found_by VARCHAR(255) NOT NULL,
    date_found VARCHAR(20) NOT NULL,
    description TEXT,
    approved BOOLEAN DEFAULT FALSE,
    file_url VARCHAR(1024) NULL,
    status VARCHAR(20) DEFAULT 'available'
);

ALTER TABLE items ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'available';

-- Insert some test data
INSERT INTO items (name, found_by, date_found, description, approved, status) VALUES
('Laptop', 'John Doe', '2024-01-15', 'Black Dell laptop found in library', TRUE, 'pending_claim'),
('Wallet', 'Jane Smith', '2024-01-20', 'Brown leather wallet with ID cards', TRUE, 'pending_claim'),
('Phone', 'Bob Johnson', '2024-01-10', 'iPhone 12 in blue case', TRUE, 'available'),
('Keys', 'Alice Brown', '2024-01-25', 'Car keys with Toyota keychain', TRUE, 'available'),
('Backpack', 'Charlie Wilson', '2024-01-18', 'Blue Nike backpack with books', TRUE, 'available'),
('Watch', 'Diana Davis', '2024-01-22', 'Silver wristwatch, no brand visible', TRUE, 'pending_claim');