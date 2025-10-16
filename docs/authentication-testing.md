# Authentication Flow Verification

## Prerequisites
- Database migrated (Flyway V1) with default admin: `admin@myblog.local` / `Admin@123`.
- Backend running locally: `./gradlew bootRun`.
- Ensure `APP_JWT_SECRET` is set in the environment if changed from default.

## 1. Login Request
```bash
curl -X POST http://localhost:8080/api/admin/login \
  -H "Content-Type: application/json" \
  -d '{ "email": "admin@myblog.local", "password": "Admin@123" }'
```

**Expected response**
```json
{
  "success": true,
  "message": "Login successful",
  "token": "<JWT_TOKEN>"
}
```
- Token is a JWT signed with HS256, expiring in 3600 seconds by default.
- If credentials are wrong, response is `401` with Spring Security default error body.

## 2. Access Protected Endpoint
Use the returned token for authenticated requests (replace `JWT_TOKEN`).
```bash
curl http://localhost:8080/api/admin/secure-check \
  -H "Authorization: Bearer JWT_TOKEN"
```
- Any protected admin endpoint should now respond with `200`.  
- Without header or with invalid token, response should be `401`.

## 3. Database Validation
After successful login, confirm `users.last_login_at` updated:
```sql
SELECT email, last_login_at FROM users WHERE email = 'admin@myblog.local';
```

## 4. Negative Scenarios
- Empty email/password → `400` validation error.
- Deactivated admin (`is_active = 0`) → login should fail (`401`).

## Notes
- Update Postman collection with the same payloads for team reuse.
- Rotate `APP_JWT_SECRET` in production deployments; keep min 32 characters.
