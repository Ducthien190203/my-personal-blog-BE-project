CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(120) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    avatar_url VARCHAR(255),
    bio TEXT,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    last_login_at DATETIME NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO users (email, password_hash, full_name, avatar_url, bio, is_active)
VALUES (
    'ducthien190203@gmail.com',
    '$2a$10$c60iJg8zeXHAWKMjNEwvKuclWB2UuK8seMrFYsuDqCsAajEutX0py',
    'Duc Thien',
    NULL,
    'Default administrator account seeded via Flyway.',
    1
);

CREATE INDEX idx_users_email ON users(email);
