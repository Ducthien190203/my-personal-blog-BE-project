ALTER TABLE about
    CHANGE COLUMN title full_name VARCHAR(255) NOT NULL,
    CHANGE COLUMN content bio LONGTEXT,
    ADD COLUMN headline VARCHAR(255) AFTER full_name,
    ADD COLUMN email_link VARCHAR(255) AFTER hero_image_url,
    ADD COLUMN twitter_link VARCHAR(255) AFTER email_link,
    ADD COLUMN github_link VARCHAR(255) AFTER twitter_link,
    ADD COLUMN linkedin_link VARCHAR(255) AFTER github_link;

CREATE TABLE about_education (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    about_id BIGINT NOT NULL,
    institution VARCHAR(255) NOT NULL,
    degree VARCHAR(255) NOT NULL,
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE,
    sort_order INT NOT NULL,
    CONSTRAINT fk_about_education_about FOREIGN KEY (about_id) REFERENCES about(id) ON DELETE CASCADE
);

CREATE TABLE about_experience (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    about_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    company VARCHAR(255) NOT NULL,
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE,
    sort_order INT NOT NULL,
    CONSTRAINT fk_about_experience_about FOREIGN KEY (about_id) REFERENCES about(id) ON DELETE CASCADE
);

CREATE TABLE about_interests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    about_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    sort_order INT NOT NULL,
    CONSTRAINT fk_about_interests_about FOREIGN KEY (about_id) REFERENCES about(id) ON DELETE CASCADE
);

CREATE TABLE about_tech_stack (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    about_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    sort_order INT NOT NULL,
    CONSTRAINT fk_about_tech_stack_about FOREIGN KEY (about_id) REFERENCES about(id) ON DELETE CASCADE
);

CREATE TABLE about_fun_facts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    about_id BIGINT NOT NULL,
    fact TEXT NOT NULL,
    sort_order INT NOT NULL,
    CONSTRAINT fk_about_fun_facts_about FOREIGN KEY (about_id) REFERENCES about(id) ON DELETE CASCADE
);

SET @about_id := (SELECT id FROM about ORDER BY id LIMIT 1);

UPDATE about
SET
    headline = 'Full-Stack Developer | Blogger | Creative Thinker',
    email_link = 'mailto:ducthien@example.com',
    twitter_link = 'https://twitter.com/ducthien',
    github_link = 'https://github.com/Ducthien190203',
    linkedin_link = 'https://www.linkedin.com/in/ducthien';

INSERT INTO about_education (about_id, institution, degree, description, start_date, end_date, sort_order)
VALUES
    (@about_id, 'CodeGym Hanoi', 'Java Fullstack Bootcamp', 'Immersive 6-month program focused on Java, Spring, and React.', '2022-01-01', '2022-06-30', 0);

INSERT INTO about_experience (about_id, title, company, description, start_date, end_date, sort_order)
VALUES
    (@about_id, 'Freelance Full-Stack Developer', 'FreelanceWorkHub', 'Building and maintaining client web applications with Spring Boot and React.', '2023-01-01', NULL, 0),
    (@about_id, 'Finance Manager', 'Finance Manager', 'Managing analytics dashboards and automation workflows.', '2021-01-01', '2022-12-31', 1);

INSERT INTO about_interests (about_id, name, sort_order)
VALUES
    (@about_id, 'UX/UI Design', 0),
    (@about_id, 'Music', 1),
    (@about_id, 'Photography', 2),
    (@about_id, 'Astrology', 3),
    (@about_id, 'Crypto', 4);

INSERT INTO about_tech_stack (about_id, name, sort_order)
VALUES
    (@about_id, 'Java', 0),
    (@about_id, 'Spring Boot', 1),
    (@about_id, 'Spring MVC', 2),
    (@about_id, 'React', 3),
    (@about_id, 'TypeScript', 4),
    (@about_id, 'Docker', 5),
    (@about_id, 'MySQL', 6),
    (@about_id, 'GitHub', 7),
    (@about_id, 'Linux', 8);

INSERT INTO about_fun_facts (about_id, fact, sort_order)
VALUES
    (@about_id, 'Coffee keeps me coding ☕', 0),
    (@about_id, 'Always reading 3+ books at once 📚', 1),
    (@about_id, 'Jazz music while coding 🎷', 2),
    (@about_id, 'Love exploring astrology & mysticism 🔮', 3);
