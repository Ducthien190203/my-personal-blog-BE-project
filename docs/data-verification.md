# Sprint 2 Data Verification

## Purpose
Ensure Flyway seed data (V3) loads correctly and public APIs expose published content for the viewer app.

## 1. Run Migrations
```bash
./gradlew flywayMigrate
```
The command migrates `V1__create_users_table.sql`, `V2__create_content_tables.sql`, and `V3__seed_demo_content.sql` into the connected MySQL database.

## 2. Inspect Seeded Data
```sql
SELECT name, slug FROM categories;
SELECT name, slug FROM tags;
SELECT title, slug, status FROM posts;
SELECT p.slug, t.slug FROM post_tags pt
JOIN posts p ON pt.post_id = p.id
JOIN tags t ON pt.tag_id = t.id;
```
Expected records:
- Categories: `technology`, `lifestyle`
- Tags: `java`, `spring-boot`, `productivity`
- Posts: both rows `status = 'PUBLISHED'`
- Post-tags mapping: Spring Boot article linked to `java` & `spring-boot`; Productivity article linked to `productivity`.

## 3. Verify Viewer APIs (requires `./gradlew bootRun`)
```bash
# List posts
curl "http://localhost:8080/api/viewer/posts?page=0&size=5"

# Get post by slug
curl "http://localhost:8080/api/viewer/posts/getting-started-with-spring-boot-3"

# List categories with counts
curl "http://localhost:8080/api/viewer/categories"

# List tags with counts
curl "http://localhost:8080/api/viewer/tags"
```
Responses should reflect seeded data: two posts, their category/tag associations, and post counts greater than zero.

## 4. Clean Up (optional)
```sql
DELETE FROM post_tags;
DELETE FROM posts;
DELETE FROM tags;
DELETE FROM categories;
```
Run only if you need to reset the environment.
