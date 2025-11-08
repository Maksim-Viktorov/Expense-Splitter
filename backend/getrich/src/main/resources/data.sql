CREATE TABLE IF NOT EXISTS users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    home_currency CHAR(3)      NOT NULL DEFAULT 'USD',
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

INSERT IGNORE INTO users (username, password, home_currency, enabled)
VALUES ('admin', 'password', 'USD', TRUE);
