/*-- Clean slate
DROP TABLE IF EXISTS session_members;
DROP TABLE IF EXISTS session_config;
DROP TABLE IF EXISTS sessions;
DROP TABLE IF EXISTS users;

-- Users (NO password, NO enabled)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- Sessions (1:1 with user)
CREATE TABLE sessions (
    session_id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (username) REFERENCES users(username) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Config
CREATE TABLE session_config (
    session_id VARCHAR(36) PRIMARY KEY,
    home_currency CHAR(3) NOT NULL DEFAULT 'USD',
    location_currency CHAR(3) NOT NULL DEFAULT 'EUR',
    FOREIGN KEY (session_id) REFERENCES sessions(session_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Members
CREATE TABLE session_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(36) NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    amount DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    FOREIGN KEY (session_id) REFERENCES sessions(session_id) ON DELETE CASCADE,
    UNIQUE KEY uniq_member_per_session (session_id, nickname)
) ENGINE=InnoDB;

-- Seed
INSERT IGNORE INTO users (username) VALUES ('admin');
*/