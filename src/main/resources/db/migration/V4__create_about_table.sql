CREATE TABLE about (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    content LONGTEXT,
    avatar_url VARCHAR(255),
    hero_image_url VARCHAR(255),
    seo_description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO about (title, content, avatar_url, hero_image_url, seo_description)
VALUES (
    'About the Author',
    '<p>Hello! I’m the creator of this blog.</p><p>I write about software design, career growth, and personal productivity.</p>',
    'https://images.myblog.local/avatar-default.png',
    'https://images.myblog.local/about-hero.png',
    'Learn more about the author behind My Personal Blog.'
);
