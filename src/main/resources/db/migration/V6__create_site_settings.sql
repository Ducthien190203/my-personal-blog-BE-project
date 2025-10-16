CREATE TABLE site_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    site_title VARCHAR(120) NOT NULL,
    site_subtitle VARCHAR(255),
    hero_title VARCHAR(255),
    hero_description TEXT,
    hero_image_url VARCHAR(255),
    contact_email VARCHAR(255),
    contact_phone VARCHAR(50),
    location VARCHAR(255),
    twitter_link VARCHAR(255),
    github_link VARCHAR(255),
    linkedin_link VARCHAR(255),
    facebook_link VARCHAR(255),
    youtube_link VARCHAR(255),
    primary_color VARCHAR(20),
    secondary_color VARCHAR(20),
    articles_published INT DEFAULT 0,
    total_views BIGINT DEFAULT 0,
    years_blog INT DEFAULT 0,
    coffees_consumed INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE site_settings_highlights (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    settings_id BIGINT NOT NULL,
    title VARCHAR(120) NOT NULL,
    description VARCHAR(255) NOT NULL,
    icon VARCHAR(120),
    sort_order INT NOT NULL,
    CONSTRAINT fk_site_settings_highlights FOREIGN KEY (settings_id) REFERENCES site_settings(id) ON DELETE CASCADE
);

INSERT INTO site_settings (
    site_title,
    site_subtitle,
    hero_title,
    hero_description,
    hero_image_url,
    contact_email,
    contact_phone,
    location,
    twitter_link,
    github_link,
    linkedin_link,
    facebook_link,
    youtube_link,
    primary_color,
    secondary_color,
    articles_published,
    total_views,
    years_blog,
    coffees_consumed)
VALUES (
    'My Personal Blog',
    'Stories of building products and growing as a developer',
    'Let''s work together',
    'I love collaborating on meaningful software projects and creating community-driven experiences.',
    'https://images.myblog.local/hero-banner.png',
    'ducthien@example.com',
    '+84 123 456 789',
    'Hanoi, Vietnam',
    'https://twitter.com/ducthien',
    'https://github.com/Ducthien190203',
    'https://linkedin.com/in/ducthien',
    'https://facebook.com/ducthien',
    'https://youtube.com/@ducthien',
    '#7f5af0',
    '#2cb67d',
    50,
    10000,
    2,
    100
);

SET @settings_id := (SELECT id FROM site_settings ORDER BY id LIMIT 1);

INSERT INTO site_settings_highlights (settings_id, title, description, icon, sort_order)
VALUES
    (@settings_id, 'Articles Published', '50+ articles covering Spring, React, and productivity.', 'file-text', 0),
    (@settings_id, 'Total Views', '10K+ reads from 50+ countries worldwide.', 'eye', 1),
    (@settings_id, 'Years Blogging', '2+ years documenting my learning journey.', 'calendar', 2),
    (@settings_id, 'Coffee Cups', '100+ cups powering code sessions.', 'coffee', 3);
