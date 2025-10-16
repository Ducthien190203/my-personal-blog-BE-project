INSERT INTO categories (name, slug, description)
VALUES
    ('Technology', 'technology', 'Insights on programming, tooling, and software practices.'),
    ('Lifestyle', 'lifestyle', 'Personal growth, productivity, and daily habits.');

INSERT INTO tags (name, slug, description)
VALUES
    ('Java', 'java', 'Java language tips and best practices.'),
    ('Spring Boot', 'spring-boot', 'Building production-ready services with Spring Boot.'),
    ('Productivity', 'productivity', 'Ideas to stay focused and organized.');

INSERT INTO posts (
    category_id,
    title,
    slug,
    excerpt,
    content,
    status,
    cover_image_url,
    read_time_minutes,
    published_at
)
VALUES
    (
        (SELECT id FROM categories WHERE slug = 'technology'),
        'Getting Started with Spring Boot 3',
        'getting-started-with-spring-boot-3',
        'A roadmap for building modern REST APIs with Spring Boot 3 and Java 17.',
        '<p>Spring Boot 3 brings native support for Java 17, improved observability, and better AOT tooling.</p><p>This guide walks through project setup, layered architecture, and deployment tips.</p>',
        'PUBLISHED',
        'https://images.myblog.local/spring-boot-cover.png',
        7,
        NOW()
    ),
    (
        (SELECT id FROM categories WHERE slug = 'lifestyle'),
        'Top 5 Productivity Rituals for Developers',
        'top-5-productivity-rituals-for-developers',
        'Daily practices that help developers stay motivated and deliver consistent results.',
        '<p>Developer productivity is more than keyboard shortcuts.</p><p>This article covers planning, mindful breaks, and learning loops that keep you sharp.</p>',
        'PUBLISHED',
        'https://images.myblog.local/productivity-cover.png',
        6,
        NOW()
    );

INSERT INTO post_tags (post_id, tag_id)
SELECT p.id, t.id
FROM posts p
JOIN tags t ON t.slug IN ('java', 'spring-boot')
WHERE p.slug = 'getting-started-with-spring-boot-3';

INSERT INTO post_tags (post_id, tag_id)
SELECT p.id, t.id
FROM posts p
JOIN tags t ON t.slug = 'productivity'
WHERE p.slug = 'top-5-productivity-rituals-for-developers';
