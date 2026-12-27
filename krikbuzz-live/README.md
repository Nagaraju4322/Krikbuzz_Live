# Krikbuzz Live

A Spring Boot + MySQL real-time cricket demo with a mobile-first web client.

## Requirements
- Java 17+
- Maven 3.8+
- MySQL 8+

## Database
```sql
CREATE DATABASE krikbuzz_live;
```

Set environment variables before running (Windows PowerShell):
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/krikbuzz_live?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USER="root"
$env:DB_PASS="YOUR_MYSQL_PASSWORD"
$env:JWT_SECRET="use-a-long-random-secret-at-least-32-characters"
$env:ADMIN_EMAIL="admin@krikbuzz.local"
$env:ADMIN_PASSWORD="choose-a-strong-admin-password"
$env:GEMINI_API_KEY="your-gemini-api-key" # optional; deterministic safe fallbacks work without it
```

Run from the project directory:
```bash
mvn clean spring-boot:run
```
Open http://localhost:8080. The simulator creates match `demo` and sends a delivery every 2.5 seconds.

## API contract
- `GET /api/health`
- `POST /api/auth/signup` `{name,email,password}`
- `POST /api/auth/login` `{email,password}` -> `{token,user}`
- Authenticated calls use `Authorization: Bearer <token>`
- `GET /api/matches`
- `GET /api/matches/demo/balls?since=0` -> ordered replay
- WebSocket `/ws?matchId=demo&since=0` -> `{type:"ball",ball:{...}}`; reconnect with last seen seq
- `POST /api/matches/demo/predictions` `{innings:1,over:1,bucket:0|1|2}` (0=0-5, 1=6-10, 2=11+)
- `GET /api/matches/demo/leaderboard`
- `GET/POST /api/matches/demo/chat` `{text}`
- `POST /api/matches/demo/ask` `{question}`
- `POST /api/matches/demo/simulate` admin only `{runs,wicket}`

## Notes
- Fan signups always receive FAN role. Admin is bootstrapped only when `ADMIN_PASSWORD` is configured.
- Gemini API key is server-side only. With no key, commentary and Ask Match use conservative deterministic fallbacks; moderation uses a local blocklist.
- The built-in Spring simple socket handler is single-instance. Redis pub/sub and multi-node load testing are deployment-scale extensions and are not enabled by this local demo.
- Hibernate creates/updates tables using `ddl-auto=update`; use migrations for production.
