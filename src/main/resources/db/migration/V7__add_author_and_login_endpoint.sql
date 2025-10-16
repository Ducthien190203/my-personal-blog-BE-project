ALTER TABLE site_settings
    ADD COLUMN author_name VARCHAR(255),
    ADD COLUMN login_endpoint VARCHAR(120) DEFAULT '/admin/login';

UPDATE site_settings
SET
    author_name = COALESCE(author_name, 'Trương Đức Thiện'),
    login_endpoint = COALESCE(login_endpoint, '/admin/login');
