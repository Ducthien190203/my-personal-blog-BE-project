ALTER TABLE posts
    ADD COLUMN featured BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE posts
SET featured = TRUE
WHERE slug IN (
    'getting-started-with-spring-boot-3',
    'top-5-productivity-rituals-for-developers'
);
