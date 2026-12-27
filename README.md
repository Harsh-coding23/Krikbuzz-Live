# Krikbuzz Live

Krikbuzz Live is a real-time cricket match centre built with Java 17, Spring Boot, MySQL, React, and Vite. The `demo` match (India vs Australia) is created automatically and its server-side simulator records a delivery every three seconds. Live balls and chat messages are delivered over WebSocket; scores and history are backed by MySQL.

## Features

- Live score, run rate, ball-by-ball commentary, and sequence-based reconnect replay.
- Demo delivery simulator with legal balls, wickets, boundaries, and extras.
- JWT sign-up/login with BCrypt password hashing and FAN/ADMIN roles.
- Per-over run predictions, duplicate/lock checks, scoring, and leaderboard.
- Persisted, moderated fan chat with a five-messages-per-ten-seconds limit.
- Match-data-grounded Q&A and asynchronously generated Gemini commentary, with local fallbacks.
- Responsive home, live match, prediction, leaderboard, chat, login, signup, and profile screens.

## Technology and folders

```text
backend/                 Spring Boot REST, JPA, security, simulator, WebSocket
  src/main/java/com/krikbuzz/
    config/              Security, WebSocket, CORS, demo/admin bootstrap
    controller/          HTTP API endpoints
    dto/                 Request and response shapes
    entity/              MySQL/JPA domain models
    exception/           JSON API error responses
    repository/          Spring Data persistence interfaces
    security/             JWT creation and request filter
    service/              Business rules and integrations
    simulator/            Scheduled demo match and post-commit ball events
    websocket/            Live event delivery and reconnect replay
frontend/                React/Vite application
.devcontainer/           GitHub Codespaces configuration
docker-compose.yml       MySQL, backend, and frontend services
.env.example             Environment variable template (no real secrets)
```

### Entity → Repository → Service → Controller

- An **Entity** is a Java object mapped to a database table using `@Entity`; `@Id` marks its primary key and `@GeneratedValue` lets the database assign numeric IDs.
- A **Repository** extends Spring Data JPA to query and save entities without handwritten SQL for common operations.
- A **Service** implements business rules, such as scoring predictions and validating whether an over is open. `@Service` registers it with Spring; `@Transactional` groups its database work atomically.
- A **Controller** maps HTTP requests to service calls. `@RestController`, `@GetMapping`, and `@PostMapping` expose JSON endpoints. Constructor injection makes dependencies explicit and easy to test.

## Run in GitHub Codespaces

Opening this repository as a Codespace uses `.devcontainer/devcontainer.json` and Docker Compose. The forwarded frontend port is **5173** (set to open a preview), backend is **8080**, and MySQL is **3306**. The frontend uses a same-origin Vite proxy for `/api` and `/ws`; Compose routes the proxy internally to the backend container, avoiding cross-port browser authentication issues.

For a local Docker run:

```bash
cp .env.example .env
# Edit .env; the Gemini key and admin account are optional.
docker compose up --build
```

Open `http://localhost:5173`. The backend is at `http://localhost:8080`; the database is on port `3306`. Stop the services with `docker compose down`. To keep MySQL data, do not remove the `mysql-data` volume. Compose has development-only defaults, but use unique credentials and a random JWT key for any shared or deployed environment.

## Run services without Compose

Start MySQL 8 and create a `krikbuzz` database/user first. Configure the variables below in your shell or IDE, then:

```bash
cd backend
mvn spring-boot:run
```

In another terminal:

```bash
cd frontend
npm install
npm run dev
```

By default, Vite proxies `/api` and `/ws` to `http://localhost:8080`. Set `VITE_BACKEND_PROXY_TARGET` to change that proxy destination, or set `VITE_API_BASE_URL` to use a direct API URL instead. Compose sets the proxy destination to `http://backend:8080`; same-origin proxying also works through Codespaces forwarded ports.

## Environment variables

Copy `.env.example` to `.env` for Compose. Important values:

| Variable | Purpose |
| --- | --- |
| `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD` | MySQL container initialization |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Spring Boot JDBC connection |
| `JWT_SECRET` | Private signing key; provide a random value of at least 32 bytes |
| `JWT_EXPIRATION_MS` | JWT lifetime in milliseconds (default 24 hours) |
| `FRONTEND_ORIGIN` | Frontend origin allowed by the API (Codespaces HTTPS origins are also allowed) |
| `GEMINI_API_KEY` | Optional Gemini key; keep it in backend environment only |
| `GEMINI_MODEL` | Optional model name (default `gemini-3.8-flash`) |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Optional initial ADMIN user; created only when both are set |

Never put real keys in React/Vite variables, source files, or version control. Without Gemini, commentary uses delivery-derived templates, Q&A returns verified database facts, and chat moderation uses its local fallback. Set both admin variables before starting the backend to bootstrap an administrator. If no administrator exists, set them and restart. Admin credentials are never provided as defaults.

## Authentication flow

1. Signup or login sends credentials over HTTPS to Spring Boot.
2. Spring verifies BCrypt hashes (signup hashes before storing), then signs a JWT containing the user identity and role.
3. React stores the token in browser local storage and Axios sends it as `Authorization: Bearer <token>`.
4. `JwtAuthenticationFilter` validates each token and loads its role. Protected operations require an authenticated FAN; `/simulate` additionally uses `@PreAuthorize("hasRole('ADMIN')")`.

Use HTTPS in a deployed environment and use a private, random JWT key. Clear local browser storage to sign out across a browser session.

## Simulator and WebSocket

`@EnableScheduling` enables the `@Scheduled` simulator. Every three seconds it locks the match row, creates a unique monotonically increasing sequence, updates the score, saves the delivery, and commits. Only legal deliveries advance the over; wides and no-balls add extras without consuming a legal ball. Byes and leg byes are extras on legal balls. After ten wickets the next delivery starts a new innings. A post-commit listener broadcasts the saved delivery immediately; Gemini commentary runs asynchronously and cannot hold up score delivery. To preserve API quota for interactive Q&A and moderation, generated commentary is limited to one request every two hours per backend instance; other deliveries use local commentary templates.

The browser connects to:

```text
ws://localhost:8080/ws?matchId=demo&since=0
```

Use `wss://` when the forwarded API URL uses HTTPS. On reconnect, send the last received `seq` as `since`; the server replays persisted events in ascending sequence order before live events. Ball messages have `type: "ball"` and include `seq`, `matchId`, `innings`, `over`, `ball`, batter/bowler, runs, extras, wicket data, commentary, timestamp, and the current score snapshot. Commentary refinements, chat, and scored leaderboard changes use `type: "commentary"`, `type: "chat"`, and `type: "leaderboard"` messages.

## HTTP API

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/health` | Public | Health status |
| `POST` | `/api/auth/signup` | Public | Create a FAN account |
| `POST` | `/api/auth/login` | Public | Login |
| `GET` | `/api/matches` | Public | List persisted matches |
| `GET` | `/api/matches/{id}/balls?since=0` | Public | Ball history after sequence |
| `POST` | `/api/matches/{id}/predictions` | FAN/ADMIN | Submit one prediction per over |
| `GET` | `/api/matches/{id}/leaderboard` | Public | Prediction standings |
| `GET` | `/api/matches/{id}/chat` | Public | Recent chat history |
| `POST` | `/api/matches/{id}/chat` | FAN/ADMIN | Moderated, rate-limited message |
| `POST` | `/api/matches/{id}/ask` | Public | Ask using recorded match statistics |
| `POST` | `/api/matches/{id}/simulate` | ADMIN | Generate one delivery manually |

Signup:

```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H 'Content-Type: application/json' \
  -d '{"email":"fan@example.com","password":"password123","name":"Rahul"}'
```

Successful signup/login returns a token and a user object (ID, name, email, role); password hashes are never returned. For private endpoints, pass the token:

```bash
curl http://localhost:8080/api/matches/demo/leaderboard
curl -X POST http://localhost:8080/api/matches/demo/predictions \
  -H "Authorization: Bearer YOUR_TOKEN" -H 'Content-Type: application/json' \
  -d '{"innings":1,"over":1,"bucket":"6-10"}'
curl -X POST http://localhost:8080/api/matches/demo/ask \
  -H 'Content-Type: application/json' -d '{"question":"Who is the top scorer?"}'
```

Prediction buckets are `0-5`, `6-10`, and `11+`. They lock as soon as a delivery is recorded for the over. Exact predictions score 10, an adjacent bucket scores 3, and other predictions score 0. Duplicate predictions and late predictions return a conflict response. Errors are JSON with an `error` field; invalid chat content returns HTTP 422 and rate limiting returns HTTP 429.

## Tests

```bash
mvn -f backend/pom.xml test
cd frontend
npm test
npm run build
```

Backend integration tests use an isolated in-memory H2 database; actual development/runtime persistence uses MySQL. Frontend tests include a small component smoke test, and `npm run build` checks the complete production bundle.

## Beginner notes

- Spring Boot starts the API and simulator from `KrikbuzzApplication`; `@EnableScheduling` turns on scheduled deliveries and `@EnableAsync` allows commentary generation off the request/score path.
- `@Scheduled` runs the simulator method every three seconds. `@PreAuthorize` guards manual simulation so only an ADMIN role can call it.
- Spring Security is stateless: there are no server-side login sessions. The JWT filter authenticates protected HTTP requests.
- WebSocket keeps a long-lived connection open for server-to-browser ball/chat events. It is not replaced by client polling; REST is used for initial match data and historical recovery.
- React fetches JSON with Axios. The live match page receives score events over WebSocket and renders them without reloading.
- MySQL stores users, matches, every delivery, predictions, and chat messages. The demo match is bootstrapped at backend startup if it does not exist.
- `@Repository`, `@Service`, and `@RestController` identify Spring-managed layers. Constructor injection is used throughout rather than field-level `@Autowired`.

## Troubleshooting

- **Database connection refused:** check MySQL health with `docker compose ps`, then `docker compose logs mysql backend`.
- **Port already in use:** stop the other service on 3306, 8080, or 5173, or update the Compose port mapping and forwarding configuration together.
- **Unauthorized protected request:** sign in again and send the returned JWT in the Authorization header.
- **No Gemini response:** check `GEMINI_API_KEY` in the backend environment. The application intentionally continues with the documented fallback behavior.
- **Browser cannot reach the API:** verify that port 8080 is forwarded and that `VITE_API_BASE_URL` points to the backend origin. Check `FRONTEND_ORIGIN` for local custom hostnames.
- **Codespaces changes to environment values:** restart/rebuild the Compose services so updated backend secrets and database settings are picked up.
