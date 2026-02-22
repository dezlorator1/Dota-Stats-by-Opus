# Implementation Plan: Dota Stats by Opus

**Date**: 2026-02-21
**Spec**: PROJECT.md
**Architecture**: Java 17 / Spring Boot 3 backend, React 18 / TypeScript / Vite frontend, PostgreSQL 15, Redis 7, Docker Compose

This document decomposes the project into 9 self-contained tasks. Each task is designed to be given to a Software Engineer subagent. Tasks must be executed in dependency order where noted.

---

## Task 1: Infrastructure + Backend Scaffold

**Dependencies**: None (first task)

**Goal**: Create the entire project skeleton — Docker Compose, Maven project with all dependencies, Spring Boot app, database schema, JPA entities/repositories, Redis config, and Dockerfiles.

### Files to Create

```
docker-compose.yml
backend/
  Dockerfile
  pom.xml
  src/main/java/com/dotastats/
    DotaStatsApplication.java
    config/
      RedisConfig.java
      CorsConfig.java
    entity/
      Player.java
      Match.java
      MatchPlayer.java
      Hero.java
      PlayerHeroStats.java
      Peer.java
    repository/
      PlayerRepository.java
      MatchRepository.java
      MatchPlayerRepository.java
      HeroRepository.java
      PlayerHeroStatsRepository.java
      PeerRepository.java
  src/main/resources/
    application.yml
    application-docker.yml
    db/migration/V1__init_schema.sql   (Flyway)
    logback-spring.xml
  src/test/java/com/dotastats/
    DotaStatsApplicationTests.java
frontend/
  Dockerfile
```

### Key Implementation Details

**docker-compose.yml** — 4 services:
- `postgres`: image `postgres:15`, port 5432, volume for data persistence, env vars: `POSTGRES_DB=dotastats`, `POSTGRES_USER=dotastats`, `POSTGRES_PASSWORD=dotastats`
- `redis`: image `redis:7-alpine`, port 6379
- `backend`: build from `./backend`, port 8080, depends_on postgres and redis, profile `docker`, env vars for DB/Redis connection
- `frontend`: build from `./frontend`, port 3001, depends_on backend

**pom.xml** — Parent: `spring-boot-starter-parent:3.2.2`. Dependencies:
- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-data-redis`
- `spring-boot-starter-validation`
- `spring-boot-starter-cache`
- `org.flywaydb:flyway-core`
- `org.postgresql:postgresql`
- `com.fasterxml.jackson.core:jackson-databind`
- `org.projectlombok:lombok` (optional, annotationProcessor)
- Test: `spring-boot-starter-test`, `org.mockito:mockito-core`
- Java 17 compiler settings

**Backend Dockerfile** — Multi-stage build:
- Stage 1: `maven:3.9-eclipse-temurin-17` — copy pom.xml, download deps, copy src, `mvn package -DskipTests`
- Stage 2: `eclipse-temurin:17-jre-alpine` — copy jar from stage 1, expose 8080, run jar with `spring.profiles.active=docker`

**Frontend Dockerfile**:
- Stage 1: `node:20-alpine` — npm install, npm run build
- Stage 2: `nginx:alpine` — copy build output to nginx, copy custom nginx.conf that proxies `/api/*` to `http://backend:8080`

**application.yml** (default profile):
```yaml
server:
  port: 8080
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/dotastats
    username: dotastats
    password: dotastats
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
  data:
    redis:
      host: localhost
      port: 6379
  flyway:
    enabled: true
    locations: classpath:db/migration
  cache:
    type: redis
    redis:
      time-to-live: 600000  # 10 minutes in ms
opendota:
  base-url: https://api.opendota.com/api
  rate-limit-per-minute: 55  # slightly under 60 for safety
logging:
  level:
    com.dotastats: INFO
```

**application-docker.yml** — Override datasource URL to `jdbc:postgresql://postgres:5432/dotastats`, redis host to `redis`.

**Flyway migration V1__init_schema.sql**:

```sql
CREATE TABLE heroes (
    id INTEGER PRIMARY KEY,              -- OpenDota hero_id
    name VARCHAR(100) NOT NULL,          -- internal name e.g. "npc_dota_hero_antimage"
    localized_name VARCHAR(100) NOT NULL,-- display name e.g. "Anti-Mage"
    icon_url VARCHAR(255),
    primary_attr VARCHAR(10),
    attack_type VARCHAR(20),
    roles TEXT,                          -- comma-separated roles
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE players (
    account_id BIGINT PRIMARY KEY,       -- OpenDota account_id
    persona_name VARCHAR(255),
    avatar_url VARCHAR(512),
    avatar_full_url VARCHAR(512),
    rank_tier INTEGER,
    profile_url VARCHAR(512),
    view_count INTEGER DEFAULT 0,        -- for "popular players" feature
    last_fetched_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE matches (
    match_id BIGINT PRIMARY KEY,
    duration_seconds INTEGER,
    start_time BIGINT,                   -- unix timestamp
    game_mode INTEGER,
    radiant_win BOOLEAN,
    radiant_gold_adv TEXT,               -- JSON array of gold advantage per minute
    radiant_xp_adv TEXT,                 -- JSON array of XP advantage per minute
    last_fetched_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE match_players (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL REFERENCES matches(match_id),
    account_id BIGINT,
    hero_id INTEGER REFERENCES heroes(id),
    player_slot INTEGER,                 -- 0-4 = radiant, 128-132 = dire
    kills INTEGER,
    deaths INTEGER,
    assists INTEGER,
    last_hits INTEGER,
    gpm INTEGER,
    xpm INTEGER,
    hero_damage INTEGER,
    tower_damage INTEGER,
    hero_healing INTEGER,
    level INTEGER,
    items JSONB,                         -- array of 6 item IDs
    is_radiant BOOLEAN,
    win BOOLEAN,
    persona_name VARCHAR(255),
    UNIQUE(match_id, player_slot)
);

CREATE TABLE player_hero_stats (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES players(account_id),
    hero_id INTEGER NOT NULL REFERENCES heroes(id),
    games INTEGER DEFAULT 0,
    wins INTEGER DEFAULT 0,
    kills_sum INTEGER DEFAULT 0,
    deaths_sum INTEGER DEFAULT 0,
    assists_sum INTEGER DEFAULT 0,
    gpm_sum INTEGER DEFAULT 0,
    xpm_sum INTEGER DEFAULT 0,
    hero_damage_sum BIGINT DEFAULT 0,
    last_hits_sum INTEGER DEFAULT 0,
    last_fetched_at TIMESTAMP,
    UNIQUE(account_id, hero_id)
);

CREATE TABLE peers (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES players(account_id),
    peer_account_id BIGINT NOT NULL,
    peer_persona_name VARCHAR(255),
    peer_avatar_url VARCHAR(512),
    games_together INTEGER DEFAULT 0,
    wins_together INTEGER DEFAULT 0,
    last_fetched_at TIMESTAMP,
    UNIQUE(account_id, peer_account_id)
);

CREATE INDEX idx_match_players_account_id ON match_players(account_id);
CREATE INDEX idx_match_players_match_id ON match_players(match_id);
CREATE INDEX idx_player_hero_stats_account ON player_hero_stats(account_id);
CREATE INDEX idx_peers_account ON peers(account_id);
CREATE INDEX idx_matches_start_time ON matches(start_time);
CREATE INDEX idx_players_view_count ON players(view_count DESC);
```

**Entity classes**: Standard JPA entities with `@Entity`, `@Table`, `@Id`, `@Column` annotations. Use Lombok `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder` if Lombok is included, otherwise write getters/setters. Each entity maps 1:1 to the corresponding table above.

**Repositories**: Standard Spring Data JPA interfaces extending `JpaRepository<Entity, IdType>`. Add custom query methods:
- `PlayerRepository`: `findTop5ByOrderByViewCountDesc()`, `findByPersonaNameContainingIgnoreCase(String name)`
- `MatchPlayerRepository`: `findByAccountId(Long accountId)`, `findByMatchId(Long matchId)`, `findByAccountIdAndMatchStartTimeBetween(...)` — may need `@Query` with join
- `PlayerHeroStatsRepository`: `findByAccountId(Long accountId)`
- `PeerRepository`: `findByAccountIdOrderByGamesTogetherDesc(Long accountId)`

**RedisConfig.java**: Configure `RedisTemplate<String, Object>` with Jackson serializer. Configure `RedisCacheManager` with default TTL of 10 minutes. Use `GenericJackson2JsonRedisSerializer`.

**CorsConfig.java**: Allow origin `http://localhost:3001` for development.

**logback-spring.xml**: Console appender, pattern with timestamp, level, logger, message. Set `com.dotastats` to INFO level.

**nginx.conf** (for frontend Dockerfile):
```nginx
server {
    listen 3001;
    root /usr/share/nginx/html;
    index index.html;

    location /api/ {
        proxy_pass http://backend:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

### Acceptance Criteria
- `docker-compose up --build` starts all 4 containers without errors
- Backend starts, connects to PostgreSQL, runs Flyway migrations, connects to Redis
- Frontend container serves a placeholder page on port 3001
- `curl http://localhost:8080/actuator/health` returns UP (add actuator dependency)

---

## Task 2: Backend Services

**Dependencies**: Task 1 (needs entities, repositories, config)

**Goal**: Implement all backend service classes — OpenDota API client, caching logic, and domain services for players, matches, heroes, and dashboard aggregation.

### Files to Create

```
backend/src/main/java/com/dotastats/
  dto/
    opendota/
      OpenDotaPlayerResponse.java
      OpenDotaSearchResponse.java
      OpenDotaMatchResponse.java
      OpenDotaMatchDetailResponse.java
      OpenDotaHeroStatsResponse.java
      OpenDotaPeerResponse.java
      OpenDotaWinLossResponse.java
      OpenDotaHeroResponse.java
    PlayerDto.java
    PlayerSearchResultDto.java
    MatchSummaryDto.java
    MatchDetailDto.java
    MatchPlayerDto.java
    HeroStatsDto.java
    DashboardDto.java
    KpiDto.java
    TrendDataDto.java
    BenchmarkDto.java
    RoleDistributionDto.java
    PeerDto.java
    HeroSynergyDto.java
    ServiceStatsDto.java
  service/
    OpenDotaApiClient.java
    RateLimiter.java
    CacheService.java
    PlayerService.java
    MatchService.java
    HeroService.java
    DashboardService.java
    StatsService.java
```

### Key Implementation Details

**OpenDotaApiClient.java**:
- Use `RestTemplate` (or `WebClient` for async, but `RestTemplate` is simpler and sufficient).
- Base URL from `application.yml` (`opendota.base-url`).
- Methods mapping to OpenDota endpoints:
  - `searchPlayers(String query)` -> `GET /search?q={query}`
  - `getPlayer(long accountId)` -> `GET /players/{accountId}`
  - `getPlayerMatches(long accountId, Map<String,String> queryParams)` -> `GET /players/{accountId}/matches`
  - `getMatchDetails(long matchId)` -> `GET /matches/{matchId}`
  - `getPlayerHeroes(long accountId)` -> `GET /players/{accountId}/heroes`
  - `getPlayerPeers(long accountId)` -> `GET /players/{accountId}/peers`
  - `getPlayerWinLoss(long accountId, Map<String,String> queryParams)` -> `GET /players/{accountId}/wl`
  - `getHeroes()` -> `GET /heroes`
  - `getPlayerRankings(long accountId, int heroId)` -> `GET /players/{accountId}/rankings`
- Every call must:
  1. Call `rateLimiter.acquire()` before making the request
  2. Log the endpoint, response status, and elapsed time at INFO level
  3. Throw `OpenDotaApiException` on non-2xx responses
  4. Throw `RateLimitException` on HTTP 429
- Use `RestTemplate.exchange()` for flexibility with headers and response types.

**RateLimiter.java**:
- Simple token-bucket or sliding-window rate limiter.
- Configured to allow `opendota.rate-limit-per-minute` (55) requests per 60 seconds.
- `acquire()` method blocks or throws `RateLimitException` if limit exceeded.
- Thread-safe (use `Semaphore` or `AtomicInteger` with timestamps).
- Implementation: Track timestamps of last N requests in a `ConcurrentLinkedQueue<Long>`. On `acquire()`, remove timestamps older than 60s; if queue size >= limit, throw exception.

**CacheService.java**:
- Generic caching logic implementing two-layer cache pattern.
- Methods like `<T> T getOrFetch(String cacheKey, Class<T> type, Supplier<T> fetcher, Function<T, Void> dbSaver)`:
  1. Check Redis (`redisTemplate.opsForValue().get(cacheKey)`) -> log "Redis HIT" at INFO
  2. If miss, log "Redis MISS" at WARN, check PostgreSQL (caller provides DB lookup)
  3. If found in DB, save to Redis, log "PostgreSQL HIT", return
  4. If miss, log "PostgreSQL MISS", call fetcher (OpenDota API), save to both Redis and DB, return
- Separate method for forced refresh (skip cache): `<T> T fetchAndUpdate(String cacheKey, Supplier<T> fetcher, Function<T, Void> dbSaver)`
- Track refresh cooldowns per player: Redis key `refresh_cooldown:{accountId}` with TTL 120s. Return 429 if cooldown active.

**PlayerService.java**:
- `searchPlayers(String query)`: Call OpenDota search API, return list of `PlayerSearchResultDto` (avatar, name, accountId).
- `getPlayer(long accountId)`: Two-layer cache lookup for player profile. Save/update in `players` table. Increment `view_count`. Return `PlayerDto`.
- `refreshPlayer(long accountId)`: Check cooldown. If OK, force-fetch from OpenDota, update all caches. If cooldown active, throw `RateLimitException`.
- `getRecentlyTrackedPlayers()`: Query `PlayerRepository.findTop5ByOrderByViewCountDesc()` for popular players.

**MatchService.java**:
- `getPlayerMatches(long accountId, MatchFilterParams params)`: Fetch player's recent matches from OpenDota (or cache). Store each match summary in `match_players` table. Return paginated `MatchSummaryDto` list. Filter params: date range, game mode, result. Pagination: offset/limit (25 per page).
- `getMatchDetail(long matchId)`: Two-layer cache for full match detail. Parse into `MatchDetailDto` including all 10 players, gold/xp advantage arrays.
- When saving match data: save to `matches` table and all 10 `match_players` rows.

**HeroService.java**:
- `getPlayerHeroes(long accountId)`: Two-layer cache. Fetch from OpenDota `/players/{id}/heroes`, save to `player_hero_stats` table. Return list of `HeroStatsDto`.
- `getAllHeroes()`: Fetch hero definitions from OpenDota `/heroes`, cache in `heroes` table (rarely changes, cache for 24h in Redis). Used for hero name/icon lookups.
- Hero icon URL format: `https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/{hero_name}.png` where `hero_name` is the internal name without `npc_dota_hero_` prefix.

**DashboardService.java**:
- `getDashboard(long accountId, int days)`: Orchestrate all dashboard data. This is the most complex service.
- **KPI Cards**: From matches within period, calculate:
  - Winrate: wins/total, plus absolute W-L string
  - Matches: count
  - Avg KDA: average (kills+assists)/max(deaths,1)
  - Form: last 10 matches win/loss, determine arrow direction
- **W-L Trend**: Group matches into 3-day buckets. Each bucket: wins, losses, winrate%.
- **GPM/XPM Trend**: Same buckets, average GPM and XPM per bucket.
- **Top Heroes**: Top 10 heroes by games played in period (from `player_hero_stats` or computed from matches). Include winrate, avg KDA, GPM, XPM.
- **Benchmarks**: Use OpenDota `/players/{id}/rankings` or compute from match data. Calculate percentile for GPM, XPM, Hero Damage/min, Healing/min, Tower Damage/min, Last Hits/min.
- **Role Distribution**: Parse `player_slot` or lane data from matches. Group by role, count games and wins.
- **Peers**: Fetch from OpenDota `/players/{id}/peers`, cache in `peers` table. Top 7 by games together. Calculate delta vs solo winrate.
- **Hero Synergies**: This requires analysis of teammates' heroes in won/lost games. Compute from match data: for each ally hero, count games and wins. Filter min 5 games. Sort for best (highest winrate) and worst (lowest winrate) allies, top 5 each.

**StatsService.java**:
- `getServiceStats()`: Return `ServiceStatsDto` with:
  - `playersTracked`: `playerRepository.count()`
  - `matchesInDb`: `matchRepository.count()`
  - `lastUpdated`: Most recent `last_fetched_at` from players table

### Important Notes for Engineer
- All OpenDota responses are JSON. Use Jackson for deserialization. OpenDota DTOs should use `@JsonProperty` or `@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)` since OpenDota uses snake_case.
- OpenDota `/players/{id}/matches` returns an array of match summaries (not full details). Each entry has: `match_id`, `player_slot`, `radiant_win`, `duration`, `game_mode`, `hero_id`, `kills`, `deaths`, `assists`, `start_time`, `gpm`, `xpm`, etc.
- OpenDota `/matches/{id}` returns full match detail including `players[]` array with all 10 players and `radiant_gold_adv[]`, `radiant_xp_adv[]` arrays.
- The `player_slot` field: 0-127 = Radiant, 128-255 = Dire. Specifically: 0,1,2,3,4 for Radiant positions, 128,129,130,131,132 for Dire.
- Win calculation: if `is_radiant` and `radiant_win`, or `!is_radiant` and `!radiant_win`.
- For hero icons: strip `npc_dota_hero_` prefix from the hero `name` field.
- Dates from OpenDota `start_time` are Unix timestamps (seconds since epoch).

### Acceptance Criteria
- All services compile and can be injected.
- OpenDota API client can fetch data (tested manually or with integration test).
- Caching logic correctly falls through Redis -> PostgreSQL -> OpenDota.
- Dashboard aggregation returns complete `DashboardDto` for a real player accountId.

---

## Task 3: Backend Controllers + Error Handling + Tests

**Dependencies**: Task 1 (entities, repositories), Task 2 (services, DTOs)

**Goal**: Implement REST controllers exposing all API endpoints the frontend needs, global error handling, custom exceptions, and comprehensive tests.

### Files to Create

```
backend/src/main/java/com/dotastats/
  controller/
    SearchController.java
    PlayerController.java
    MatchController.java
    HeroController.java
    StatsController.java
  exception/
    GlobalExceptionHandler.java
    PlayerNotFoundException.java
    OpenDotaApiException.java
    RateLimitException.java
    CooldownActiveException.java
    ErrorResponse.java

backend/src/test/java/com/dotastats/
  service/
    CacheServiceTest.java
    PlayerServiceTest.java
    MatchServiceTest.java
    HeroServiceTest.java
    DashboardServiceTest.java
  controller/
    SearchControllerTest.java
    PlayerControllerTest.java
    MatchControllerTest.java
    HeroControllerTest.java
    StatsControllerTest.java
```

### API Endpoints

All endpoints prefixed with `/api`.

**SearchController**:
- `GET /api/search?q={query}` -> `List<PlayerSearchResultDto>` — Search players by name

**PlayerController**:
- `GET /api/players/{accountId}` -> `PlayerDto` — Player profile
- `POST /api/players/{accountId}/refresh` -> `PlayerDto` — Force refresh (with cooldown check)
- `GET /api/players/{accountId}/dashboard?days={7|30|90}` -> `DashboardDto` — Full dashboard data
- `GET /api/players/{accountId}/matches?page={0}&size={25}&mode={}&result={}&dateFrom={}&dateTo={}` -> `Page<MatchSummaryDto>` — Player matches with filters and pagination
- `GET /api/players/{accountId}/heroes` -> `List<HeroStatsDto>` — Player hero stats
- `GET /api/players/popular` -> `List<PlayerDto>` — Top 5 popular players

**MatchController**:
- `GET /api/matches/{matchId}` -> `MatchDetailDto` — Full match detail

**HeroController**:
- `GET /api/heroes` -> `List<HeroDto>` — All heroes (for icons/names lookup)

**StatsController**:
- `GET /api/stats` -> `ServiceStatsDto` — Service statistics

### Error Handling

**ErrorResponse.java**:
```java
public class ErrorResponse {
    private String error;       // e.g. "NOT_FOUND"
    private String message;     // e.g. "Player not found"
    private int status;         // e.g. 404
    private LocalDateTime timestamp;
}
```

**GlobalExceptionHandler.java** (`@RestControllerAdvice`):
- `PlayerNotFoundException` -> 404 NOT_FOUND
- `OpenDotaApiException` -> 502 BAD_GATEWAY with message "External API error"
- `RateLimitException` -> 429 TOO_MANY_REQUESTS with message "Rate limit exceeded. Please try again later."
- `CooldownActiveException` -> 429 TOO_MANY_REQUESTS with message "Refresh is on cooldown. Please wait."
- `Exception` (catch-all) -> 500 INTERNAL_SERVER_ERROR
- Log all exceptions at ERROR level with stack trace.

### Tests

**Unit Tests (JUnit 5 + Mockito)**:
- `CacheServiceTest`: Test Redis hit returns cached value. Test Redis miss + PostgreSQL hit returns DB value and caches in Redis. Test both miss triggers fetcher. Test forced refresh bypasses cache.
- `PlayerServiceTest`: Test `searchPlayers` calls OpenDota client. Test `getPlayer` uses cache. Test `refreshPlayer` with cooldown active throws exception. Test view count increment.
- `MatchServiceTest`: Test `getPlayerMatches` with filters. Test pagination. Test `getMatchDetail` caching.
- `HeroServiceTest`: Test hero data retrieval and caching.
- `DashboardServiceTest`: Test KPI calculation (winrate, KDA, form). Test trend data grouping into 3-day buckets. Test role distribution aggregation. Test benchmark percentile calculation.

**Integration Tests (MockMvc)**:
- `SearchControllerTest`: Mock service, test `GET /api/search?q=dendi` returns JSON array.
- `PlayerControllerTest`: Test `GET /api/players/123` returns player JSON. Test `POST /api/players/123/refresh` during cooldown returns 429. Test invalid accountId returns 404.
- `MatchControllerTest`: Test `GET /api/matches/123` returns match detail. Test not found returns 404.
- `HeroControllerTest`: Test `GET /api/heroes` returns hero list.
- `StatsControllerTest`: Test `GET /api/stats` returns stats JSON.

All integration tests should use `@WebMvcTest` with `@MockBean` for service dependencies and verify HTTP status codes, response body structure, and content type.

### Acceptance Criteria
- All endpoints return correct JSON structure.
- Error responses follow the `{ error, message, status, timestamp }` format.
- All unit tests pass.
- All integration tests pass.
- `mvn test` runs green.

---

## Task 4: Frontend Scaffold + Common Components

**Dependencies**: Task 1 (needs the frontend Dockerfile and docker-compose setup to be defined, but can be built in parallel with Tasks 2-3 as long as API contract is agreed upon)

**Goal**: Set up the complete React/TypeScript/Vite project, CSS theme, i18n, API client, routing, and all reusable common components.

### Files to Create

```
frontend/
  package.json
  tsconfig.json
  tsconfig.node.json
  vite.config.ts
  index.html
  nginx.conf
  public/
    favicon.ico
  src/
    main.tsx
    App.tsx
    vite-env.d.ts
    styles/
      globals.css
      variables.css
      components.css
    i18n/
      index.ts
      locales/
        en.json
        ru.json
    api/
      client.ts
      types.ts
      endpoints.ts
    hooks/
      useApi.ts
    components/
      Layout/
        Layout.tsx
        Layout.css
      Header/
        Header.tsx
        Header.css
      LanguageSwitcher/
        LanguageSwitcher.tsx
        LanguageSwitcher.css
      Skeleton/
        Skeleton.tsx
        Skeleton.css
      ErrorState/
        ErrorState.tsx
        ErrorState.css
      EmptyState/
        EmptyState.tsx
        EmptyState.css
      ErrorBoundary/
        ErrorBoundary.tsx
      Toast/
        Toast.tsx
        Toast.css
        ToastContext.tsx
    pages/
      Home/
        Home.tsx
      Player/
        PlayerLayout.tsx
        Dashboard.tsx
        Matches.tsx
        Heroes.tsx
      Match/
        MatchDetail.tsx
```

### Key Implementation Details

**package.json** — Dependencies:
```json
{
  "dependencies": {
    "react": "^18.2.0",
    "react-dom": "^18.2.0",
    "react-router-dom": "^6.21.0",
    "@tanstack/react-query": "^5.17.0",
    "axios": "^1.6.0",
    "recharts": "^2.10.0",
    "i18next": "^23.7.0",
    "react-i18next": "^14.0.0",
    "i18next-browser-languagedetector": "^7.2.0"
  },
  "devDependencies": {
    "@types/react": "^18.2.0",
    "@types/react-dom": "^18.2.0",
    "@vitejs/plugin-react": "^4.2.0",
    "typescript": "^5.3.0",
    "vite": "^5.0.0",
    "vitest": "^1.2.0",
    "@testing-library/react": "^14.1.0",
    "@testing-library/jest-dom": "^6.2.0",
    "jsdom": "^23.2.0"
  }
}
```

**vite.config.ts**:
```typescript
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3001,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
```

**variables.css** — CSS custom properties from the spec:
```css
:root {
  --bg-primary: #0d1117;
  --bg-card: #161b27;
  --accent-blue: #5b9cf6;
  --accent-green: #4ade80;
  --accent-red: #f87171;
  --accent-gold: #fbbf24;
  --text-primary: #e2e8f0;
  --text-secondary: #8b9ab5;
  --border: #243044;

  --font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
  --border-radius: 8px;
  --card-padding: 16px;
  --transition: 0.2s ease;
}
```

**globals.css**: Reset styles, body background `var(--bg-primary)`, color `var(--text-primary)`, font-family. Box-sizing border-box. Dark scrollbar styling.

**i18n/index.ts**: Initialize i18next with `react-i18next`, language detector, fallback `en`. Load from `/locales/en.json` and `/locales/ru.json`.

**en.json / ru.json** — Translation keys (at minimum, scaffold the structure):
```json
{
  "common": {
    "search": "Search",
    "refresh": "Refresh",
    "retry": "Retry",
    "loading": "Loading...",
    "noData": "No data available",
    "back": "Back",
    "resetFilters": "Reset Filters"
  },
  "home": {
    "title": "Dota Stats by Opus",
    "searchPlaceholder": "Search player by name...",
    "recentlyViewed": "Recently Viewed",
    "serviceStats": "Service Stats",
    "popularPlayers": "Popular Players",
    "playersTracked": "Players Tracked",
    "matchesInDb": "Matches in DB",
    "lastUpdated": "Last Updated"
  },
  "player": {
    "dashboard": "Dashboard",
    "matches": "Matches",
    "heroes": "Heroes",
    "winrate": "Winrate",
    "avgKda": "Avg KDA",
    "form": "Form",
    "wlTrend": "W-L Trend",
    "absolute": "Absolute",
    "winratePercent": "Winrate %",
    "gpmXpmTrend": "GPM / XPM Trend",
    "topHeroes": "Top Heroes",
    "benchmarks": "Benchmarks",
    "roleDistribution": "Role Distribution",
    "peers": "Peers",
    "heroSynergies": "Hero Synergies",
    "bestAllies": "Best Allies",
    "worstAllies": "Worst Allies"
  },
  "match": {
    "radiantVictory": "Radiant Victory",
    "direVictory": "Dire Victory",
    "radiant": "Radiant",
    "dire": "Dire",
    "duration": "Duration",
    "goldAdvantage": "Gold Advantage",
    "xpAdvantage": "XP Advantage"
  },
  "table": {
    "hero": "Hero",
    "result": "Result",
    "kda": "K/D/A",
    "gpm": "GPM",
    "xpm": "XPM",
    "duration": "Duration",
    "date": "Date",
    "mode": "Mode",
    "games": "Games",
    "player": "Player",
    "level": "Level",
    "lastHits": "LH",
    "heroDamage": "HD",
    "towerDamage": "TD",
    "items": "Items",
    "gamesTogether": "Games Together",
    "winrateTogether": "Winrate Together",
    "deltaVsSolo": "Δ vs Solo"
  },
  "roles": {
    "safeLane": "Safe Lane",
    "mid": "Mid",
    "offLane": "Off Lane",
    "softSupport": "Soft Support",
    "hardSupport": "Hard Support"
  },
  "errors": {
    "playerNotFound": "Player not found",
    "apiError": "Failed to load data",
    "rateLimited": "Too many requests. Please wait.",
    "networkError": "Network error. Check your connection."
  },
  "time": {
    "daysAgo": "{{count}} days ago",
    "hoursAgo": "{{count}} hours ago",
    "minutesAgo": "{{count}} minutes ago",
    "justNow": "just now"
  },
  "period": {
    "7days": "7 Days",
    "30days": "30 Days",
    "90days": "90 Days"
  },
  "filters": {
    "dateFrom": "Date From",
    "dateTo": "Date To",
    "gameMode": "Game Mode",
    "result": "Result",
    "all": "All",
    "win": "Win",
    "loss": "Loss"
  }
}
```

Russian translations (`ru.json`): Same structure, translate all values to Russian. Do NOT translate hero names, game modes, or player nicknames.

**api/types.ts** — TypeScript interfaces:
```typescript
export interface Player {
  accountId: number;
  personaName: string;
  avatarUrl: string;
  avatarFullUrl: string;
  rankTier: number | null;
  profileUrl: string;
  viewCount: number;
}

export interface MatchSummary {
  matchId: number;
  heroId: number;
  heroName: string;
  heroIcon: string;
  win: boolean;
  kills: number;
  deaths: number;
  assists: number;
  gpm: number;
  xpm: number;
  durationSeconds: number;
  startTime: number;
  gameMode: string;
}

export interface MatchDetail {
  matchId: number;
  durationSeconds: number;
  startTime: number;
  gameMode: string;
  radiantWin: boolean;
  players: MatchPlayer[];
  radiantGoldAdv: number[];
  radiantXpAdv: number[];
}

export interface MatchPlayer {
  accountId: number;
  personaName: string;
  heroId: number;
  heroName: string;
  heroIcon: string;
  level: number;
  kills: number;
  deaths: number;
  assists: number;
  lastHits: number;
  gpm: number;
  xpm: number;
  heroDamage: number;
  towerDamage: number;
  items: number[];
  isRadiant: boolean;
  win: boolean;
}

export interface HeroStats {
  heroId: number;
  heroName: string;
  heroIcon: string;
  games: number;
  wins: number;
  winrate: number;
  avgKda: number;
  avgGpm: number;
  avgXpm: number;
  avgHeroDamage: number;
  avgLastHits: number;
}

export interface Dashboard {
  kpis: KpiData;
  wlTrend: TrendBucket[];
  gpmXpmTrend: TrendBucket[];
  topHeroes: HeroStats[];
  benchmarks: Benchmark[];
  roleDistribution: RoleData[];
  peers: PeerData[];
  bestAllies: HeroSynergy[];
  worstAllies: HeroSynergy[];
}

export interface KpiData {
  winrate: number;
  wins: number;
  losses: number;
  matches: number;
  avgKda: number;
  formWins: number;
  formLosses: number;
}

export interface TrendBucket {
  startDate: string;
  endDate: string;
  wins: number;
  losses: number;
  winrate: number;
  avgGpm: number;
  avgXpm: number;
}

export interface Benchmark {
  metric: string;
  value: number;
  percentile: number;
}

export interface RoleData {
  role: string;
  games: number;
  wins: number;
  winrate: number;
}

export interface PeerData {
  accountId: number;
  personaName: string;
  avatarUrl: string;
  gamesTogether: number;
  winsTogether: number;
  winrateTogether: number;
  soloWinrate: number;
  delta: number;
}

export interface HeroSynergy {
  heroId: number;
  heroName: string;
  heroIcon: string;
  games: number;
  wins: number;
  winrate: number;
}

export interface ServiceStats {
  playersTracked: number;
  matchesInDb: number;
  lastUpdated: string;
}

export interface ApiError {
  error: string;
  message: string;
  status: number;
  timestamp: string;
}
```

**api/client.ts** — Axios instance:
- Base URL: `/api` (relative, proxied by Vite/nginx)
- Request interceptor: add `Content-Type: application/json`
- Response interceptor: on error, log to console with context (endpoint, status, data). Show toast for network errors. Transform error into consistent format.

**api/endpoints.ts** — Functions wrapping Axios calls:
- `searchPlayers(query: string): Promise<Player[]>`
- `getPlayer(accountId: number): Promise<Player>`
- `refreshPlayer(accountId: number): Promise<Player>`
- `getDashboard(accountId: number, days: number): Promise<Dashboard>`
- `getPlayerMatches(accountId: number, params: MatchFilterParams): Promise<PaginatedResponse<MatchSummary>>`
- `getPlayerHeroes(accountId: number): Promise<HeroStats[]>`
- `getMatchDetail(matchId: number): Promise<MatchDetail>`
- `getHeroes(): Promise<Hero[]>`
- `getServiceStats(): Promise<ServiceStats>`
- `getPopularPlayers(): Promise<Player[]>`

**hooks/useApi.ts**: Custom hooks wrapping TanStack Query:
- `useSearchPlayers(query)` — with `enabled: query.length >= 2`, debounce
- `usePlayer(accountId)`
- `useDashboard(accountId, days)`
- `usePlayerMatches(accountId, params)`
- `usePlayerHeroes(accountId)`
- `useMatchDetail(matchId)`
- `useServiceStats()`
- `usePopularPlayers()`
Each hook returns `{ data, isLoading, isError, error, refetch }`.

**App.tsx** — React Router setup:
```tsx
<QueryClientProvider client={queryClient}>
  <BrowserRouter>
    <Routes>
      <Route path="/" element={<Layout />}>
        <Route index element={<Home />} />
        <Route path="player/:accountId" element={<PlayerLayout />}>
          <Route index element={<Dashboard />} />
          <Route path="matches" element={<Matches />} />
          <Route path="heroes" element={<Heroes />} />
        </Route>
        <Route path="match/:matchId" element={<MatchDetail />} />
      </Route>
    </Routes>
  </BrowserRouter>
</QueryClientProvider>
```

**Layout.tsx**: Renders `<Header />` and `<Outlet />`.

**Header.tsx**: Left: Clickable app title/logo linking to `/`. Right: `<LanguageSwitcher />`. Sticky top.

**LanguageSwitcher.tsx**: Two buttons/toggle: EN | RU. Uses `i18next.changeLanguage()`. Highlight active language.

**Skeleton.tsx**: Animated placeholder component. Props: `width`, `height`, `variant` ('text' | 'circle' | 'rect'). CSS animation: shimmer effect with `--bg-card` colors.

**ErrorState.tsx**: Props: `message: string`, `onRetry?: () => void`. Displays error icon, message text, and Retry button if `onRetry` provided.

**EmptyState.tsx**: Props: `message: string`, optional `icon`. Displays centered message for empty data.

**ErrorBoundary.tsx**: React class component. Catches render errors. Displays `<ErrorState />` with "Something went wrong" message. Logs error to console.

**Toast/ToastContext.tsx**: React context + provider. `useToast()` hook returning `showToast(message, type)`. Types: `error`, `success`, `info`. Auto-dismiss after 5 seconds. Toast renders as fixed position bottom-right.

**Page files**: Create placeholder components (just returning a div with the page name) for Home, PlayerLayout, Dashboard, Matches, Heroes, MatchDetail. These will be implemented in Tasks 5-7.

### Acceptance Criteria
- `npm run dev` starts Vite dev server on port 3001.
- All routes render their placeholder components.
- Language switching between EN/RU works.
- Dark theme is applied.
- Skeleton, ErrorState, EmptyState components render correctly.
- Toast notifications appear and auto-dismiss.
- Axios client is configured and API hooks are defined.
- TypeScript compiles without errors.

---

## Task 5: Frontend Pages -- Home + Player Layout

**Dependencies**: Task 4 (needs scaffold, common components, API hooks, types)

**Goal**: Implement the Home page and Player Layout page fully.

### Files to Modify

```
frontend/src/
  pages/
    Home/
      Home.tsx
      Home.css
      SearchBar.tsx
      SearchBar.css
      RecentlyViewed.tsx
      RecentlyViewed.css
      ServiceStatsCards.tsx
      ServiceStatsCards.css
      PopularPlayers.tsx
      PopularPlayers.css
    Player/
      PlayerLayout.tsx
      PlayerLayout.css
      PlayerHeader.tsx
      PlayerHeader.css
      PlayerTabs.tsx
      PlayerTabs.css
  hooks/
    useRecentlyViewed.ts
```

### Key Implementation Details

**Home.tsx**:
- Layout: Title "Dota Stats by Opus" centered at top. Below: `<SearchBar />`. Then two-column or stacked sections: `<RecentlyViewed />`, `<ServiceStatsCards />`, `<PopularPlayers />`.

**SearchBar.tsx**:
- Input field with search icon.
- Debounced search (300ms delay) — call `useSearchPlayers(query)` when query >= 2 chars.
- Dropdown below input showing results: each row has avatar (32x32 rounded), persona name, accountId.
- Click on result: navigate to `/player/{accountId}`. Close dropdown. Add to recently viewed.
- Close dropdown on click outside (use `useRef` + `useEffect` with click listener).

**useRecentlyViewed.ts**:
- Custom hook managing localStorage key `dota_stats_recently_viewed`.
- Stores array of `{ accountId, personaName, avatarUrl, viewedAt }`, max 5 entries.
- `addToRecentlyViewed(player)`: Prepend, deduplicate by accountId, trim to 5.
- `getRecentlyViewed()`: Read from localStorage, parse JSON.

**RecentlyViewed.tsx**:
- Uses `useRecentlyViewed()` hook.
- Renders up to 5 cards. Each card: avatar, persona name, relative date of last view.
- Click on card: navigate to player profile.
- If empty: show `<EmptyState />` with "No recently viewed players".

**ServiceStatsCards.tsx**:
- Uses `useServiceStats()` hook.
- Three cards in a row: "Players Tracked" (number), "Matches in DB" (number), "Last Updated" (relative date).
- Shows `<Skeleton />` while loading.

**PopularPlayers.tsx**:
- Uses `usePopularPlayers()` hook.
- Up to 5 cards, each: avatar, persona name, rank badge (if available).
- Click navigates to player profile.
- Shows `<Skeleton />` while loading, `<EmptyState />` if no data.

**PlayerLayout.tsx**:
- Route: `/player/:accountId` — wrapping child routes (Dashboard, Matches, Heroes).
- Uses `usePlayer(accountId)` to fetch player data.
- Renders `<PlayerHeader />` and `<PlayerTabs />` at top, then `<Outlet context={{ player, refetch }} />`.
- On mount: add player to recently viewed.

**PlayerHeader.tsx**:
- Props from player data: avatar (64x64), persona name (large text), rank tier badge, profile URL.
- Refresh button: calls `refreshPlayer(accountId)`. Show loading spinner on button during refresh. On 429 response, show toast "Refresh on cooldown".
- Rank badge: Dota 2 rank images can be derived from `rank_tier` (first digit = medal, second digit = stars). Use OpenDota rank images or placeholder text like "Legend 3".

**PlayerTabs.tsx**:
- Three tabs: Dashboard | Matches | Heroes.
- Uses `NavLink` from React Router for active tab styling.
- Links: `/player/{accountId}`, `/player/{accountId}/matches`, `/player/{accountId}/heroes`.
- Active tab: accent blue underline.

### Acceptance Criteria
- Home page renders search, recently viewed, stats, popular players.
- Search shows dropdown results from API (or mocked).
- Clicking a search result navigates to `/player/{accountId}`.
- Recently viewed persists across page reloads (localStorage).
- Player layout shows header with avatar, name, rank, refresh button.
- Tab navigation works correctly between Dashboard/Matches/Heroes.
- All loading and error states handled.

---

## Task 6: Frontend Pages -- Player Dashboard

**Dependencies**: Task 4 (scaffold), Task 5 (PlayerLayout providing context)

**Goal**: Implement the full Player Dashboard page with all widgets: KPI cards, charts, tables.

### Files to Create/Modify

```
frontend/src/
  pages/
    Player/
      Dashboard.tsx
      Dashboard.css
      components/
        PeriodFilter.tsx
        PeriodFilter.css
        KpiCards.tsx
        KpiCards.css
        WinLossTrend.tsx
        WinLossTrend.css
        GpmXpmTrend.tsx
        GpmXpmTrend.css
        TopHeroes.tsx
        TopHeroes.css
        Benchmarks.tsx
        Benchmarks.css
        RoleDistribution.tsx
        RoleDistribution.css
        PeersTable.tsx
        PeersTable.css
        HeroSynergies.tsx
        HeroSynergies.css
```

### Key Implementation Details

**Dashboard.tsx**:
- Uses `useDashboard(accountId, days)` hook.
- State: `days` (default 30), managed by `<PeriodFilter />`.
- Layout: Period filter at top. Then grid of widgets:
  - Row 1: 4 KPI cards
  - Row 2: W-L Trend chart (full width or half) | GPM/XPM Trend (half)
  - Row 3: Top Heroes table (full width)
  - Row 4: Benchmarks (3x2 grid of cards)
  - Row 5: Role Distribution
  - Row 6: Peers table | Hero Synergies (side by side)
- Each widget is independently wrapped with loading/error handling. A failed widget shows `<ErrorState />` with retry, not breaking other widgets.

**PeriodFilter.tsx**:
- Three buttons: "7 Days", "30 Days", "90 Days".
- Active button highlighted. On click, update parent state.

**KpiCards.tsx**:
- 4 cards in a flex row.
- **Winrate card**: Large percentage (e.g., "58.3%"), subtitle "42W 30L". Color: green if >50%, red if <50%.
- **Matches card**: Large number (e.g., "72"), label "Matches".
- **Avg KDA card**: Large number (e.g., "3.45"), label "Avg KDA".
- **Form card**: Arrow icon (up/right/down based on wins in last 10). Text: "7W 3L last 10". Arrow up if >= 7 wins (green), right if 4-6 (yellow), down if <= 3 (red).

**WinLossTrend.tsx**:
- Recharts `<BarChart>` with stacked bars.
- X-axis: date labels per 3-day bucket.
- Toggle buttons: "Absolute" (stacked W/L counts) | "Winrate %" (single bar showing %).
- Wins = `--accent-green`, Losses = `--accent-red`.
- Responsive container via `<ResponsiveContainer>`.

**GpmXpmTrend.tsx**:
- Recharts `<LineChart>`.
- Toggle: "GPM" | "XPM" | "Both".
- GPM line: `--accent-gold`. XPM line: `--accent-blue`.
- X-axis: same date buckets. Y-axis: values.

**TopHeroes.tsx**:
- Table with up to 10 rows.
- Columns: Hero (icon 32x32 + name), Games, Winrate (with progress bar), KDA, GPM, XPM.
- Winrate progress bar: green fill if >55%, yellow if 45-55%, red if <45%. Shows percentage text.
- Hero icon URL: `https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/{hero_name}.png`.

**Benchmarks.tsx**:
- 6 cards in a 3x2 grid.
- Each card: metric name (translated), value, badge "Top X%".
- Badge color: `--accent-gold` if percentile > 80%, `--accent-blue` if 50-79%, `--text-secondary` if < 50%.

**RoleDistribution.tsx**:
- Recharts `<BarChart>` horizontal (layout="vertical").
- 5 bars (Safe Lane, Mid, Off Lane, Soft Support, Hard Support).
- Each bar label: role name (translated), games count, winrate %.
- Bar fill: `--accent-blue`.

**PeersTable.tsx**:
- Table with top 7 peers.
- Columns: Player (avatar + name, clickable -> `/player/{accountId}`), Games Together, Winrate Together, Delta vs Solo (green if positive, red if negative).

**HeroSynergies.tsx**:
- Two tables side by side: "Best Allies" and "Worst Allies".
- Each table: top 5 heroes with min 5 games.
- Columns: Hero (icon + name), Games, Winrate.
- Best allies sorted by winrate DESC, worst by winrate ASC.

### Recharts Styling Notes
- Use dark theme: `stroke` and `fill` with CSS variable colors.
- Tooltip: dark background (`--bg-card`), light text (`--text-primary`), border (`--border`).
- Grid lines: subtle (`--border`).
- Axis text: `--text-secondary`.
- Legend: `--text-primary`.

### Acceptance Criteria
- Period filter toggles refresh all dashboard data.
- All 4 KPI cards display with correct values and colors.
- W-L Trend chart renders stacked bars, toggle switches between absolute and winrate%.
- GPM/XPM chart renders lines, toggle works.
- Top Heroes shows up to 10 rows with colored winrate progress bars.
- Benchmarks display 6 cards with colored badges.
- Role Distribution renders horizontal bars.
- Peers table shows clickable player names.
- Hero Synergies shows two tables side by side.
- Each widget handles its own loading/error state independently.

---

## Task 7: Frontend Pages -- Matches, Heroes, Match Detail

**Dependencies**: Task 4 (scaffold), Task 5 (PlayerLayout)

**Goal**: Implement the Matches list page, Heroes page, and Match Detail page.

### Files to Create/Modify

```
frontend/src/
  pages/
    Player/
      Matches.tsx
      Matches.css
      components/
        MatchFilters.tsx
        MatchFilters.css
        MatchesTable.tsx
        MatchesTable.css
        Pagination.tsx
        Pagination.css
      Heroes.tsx
      Heroes.css
      components/
        HeroesTable.tsx
        HeroesTable.css
    Match/
      MatchDetail.tsx
      MatchDetail.css
      components/
        MatchHeader.tsx
        MatchHeader.css
        TeamTable.tsx
        TeamTable.css
        AdvantageChart.tsx
        AdvantageChart.css
  utils/
    formatters.ts
```

### Key Implementation Details

**utils/formatters.ts**:
- `formatDuration(seconds: number): string` -> "38:24" format
- `formatRelativeDate(unixTimestamp: number): string` -> "2 days ago", "3 hours ago", etc.
- `formatFullDate(unixTimestamp: number): string` -> "Feb 21, 2026 14:30"
- `formatGameMode(mode: number): string` -> "All Pick", "Ranked All Pick", etc. (lookup table for OpenDota game mode IDs)

**Matches.tsx**:
- Uses `usePlayerMatches(accountId, filterParams)`.
- State: `filterParams` (dateFrom, dateTo, gameMode, result, page).
- Layout: `<MatchFilters />` at top, `<MatchesTable />` below, `<Pagination />` at bottom.

**MatchFilters.tsx**:
- Date pickers (HTML `<input type="date">`) for "From" and "To".
- Game Mode dropdown: "All", "All Pick", "Ranked All Pick", "Captains Mode", etc.
- Result dropdown: "All", "Win", "Loss".
- "Reset Filters" button — clears all filters to defaults.
- On any filter change, reset page to 0 and trigger data refetch.

**MatchesTable.tsx**:
- Table columns: Hero (32x32 icon + name), Result ("WIN" green / "LOSS" red), K/D/A, GPM, XPM, Duration (formatted), Date (relative, full date in `title` attr for hover tooltip), Mode.
- Each row is clickable -> navigate to `/match/{matchId}`.
- Row hover: subtle background highlight.
- Shows `<Skeleton />` rows while loading. `<EmptyState />` if no matches.

**Pagination.tsx**:
- Props: `currentPage`, `totalPages`, `onPageChange`.
- Shows: "< 1 2 3 ... 10 >" style pagination.
- 25 items per page.
- Disable prev/next at boundaries.

**Heroes.tsx**:
- Uses `usePlayerHeroes(accountId)`.
- State: `sortField` (default "games"), `sortDirection` (default "desc").
- Renders `<HeroesTable />`.

**HeroesTable.tsx**:
- Columns: Hero (32x32 icon + name), Games, Winrate (progress bar), KDA, Avg GPM, Avg XPM, Avg Hero Damage, Avg Last Hits.
- Clickable column headers toggle sort. Show arrow indicator (up/down) on active sort column.
- Sorting is client-side (all hero data is loaded at once).
- Winrate progress bar: same coloring as Top Heroes on dashboard.

**MatchDetail.tsx**:
- Route: `/match/:matchId`. Uses `useMatchDetail(matchId)`.
- Layout: `<MatchHeader />`, then `<TeamTable team="radiant" />`, `<TeamTable team="dire" />`, then `<AdvantageChart type="gold" />`, `<AdvantageChart type="xp" />`.

**MatchHeader.tsx**:
- Large text: "Radiant Victory" (green) or "Dire Victory" (red).
- Below: Duration (formatted), Date (full), Game Mode.
- "Back" button: `useNavigate(-1)` or link to previous page.

**TeamTable.tsx**:
- Props: `players: MatchPlayer[]`, `teamName: string`, `highlightAccountId?: number`.
- Header: "Radiant" (green) or "Dire" (red).
- Columns: Player (click -> `/player/{accountId}`), Hero (icon + name), Level, K/D/A, LH, GPM, XPM, HD, TD, Items (6 icons).
- Item icons: `https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/items/{item_name}.png`. Empty slots: grey placeholder box.
- If `highlightAccountId` matches a player row, apply highlighted background (subtle `--accent-blue` with low opacity).
- The `highlightAccountId` can come from URL search params or navigation state (e.g., `?from=player&accountId=123`). If user navigated from a player page, highlight that player.

**AdvantageChart.tsx**:
- Recharts `<AreaChart>` or `<LineChart>`.
- Single line showing advantage values (positive = Radiant ahead).
- X-axis: minutes (index of the array).
- Y-axis: gold/xp value.
- Zero line: dashed reference line at y=0.
- Fill area: green above zero, red below zero (use `<defs>` with gradient or two areas).
- Title: "Gold Advantage" or "XP Advantage".

### Acceptance Criteria
- Matches page shows filtered, paginated table of matches.
- All filters work and reset correctly.
- Clicking a match row navigates to match detail.
- Heroes page shows sortable table with all columns.
- Clicking column headers sorts correctly.
- Match detail shows header, both team tables, gold/xp charts.
- Player names in match detail are clickable.
- Current player is highlighted in match detail.
- Date formatting works correctly (relative and full).
- Empty and loading states handled on all pages.

---

## Task 8: Frontend Tests

**Dependencies**: Tasks 4-7 (all frontend components must exist)

**Goal**: Set up Vitest + React Testing Library and write tests for key components.

### Files to Create

```
frontend/
  vitest.config.ts
  src/
    test/
      setup.ts
    components/
      __tests__/
        Skeleton.test.tsx
        ErrorState.test.tsx
    pages/
      Home/
        __tests__/
          SearchBar.test.tsx
      Player/
        components/
          __tests__/
            KpiCards.test.tsx
            HeroesTable.test.tsx
        __tests__/
          Matches.test.tsx
```

### Key Implementation Details

**vitest.config.ts**:
```typescript
import { defineConfig } from 'vitest/config';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  test: {
    environment: 'jsdom',
    globals: true,
    setupFiles: './src/test/setup.ts',
  },
});
```

**src/test/setup.ts**:
```typescript
import '@testing-library/jest-dom';
// Mock i18next
jest.mock('react-i18next', () => ({
  useTranslation: () => ({
    t: (key: string) => key,
    i18n: { changeLanguage: jest.fn() },
  }),
  Trans: ({ children }: any) => children,
}));
```

**KpiCards.test.tsx**:
- Test renders 4 KPI cards with correct values.
- Test winrate card shows green when > 50%.
- Test winrate card shows red when < 50%.
- Test form card shows up arrow when >= 7 wins.
- Test form card shows down arrow when <= 3 wins.
- Test form card shows right arrow for 4-6 wins.

**Matches.test.tsx** (MatchesTable):
- Test renders table rows matching data length.
- Test "WIN" shows in green, "LOSS" in red.
- Test duration is formatted correctly (e.g., 2304 -> "38:24").
- Test clicking a row navigates (mock `useNavigate`).
- Test empty state shown when no matches.

**HeroesTable.test.tsx**:
- Test default sort by games descending.
- Test clicking "Winrate" header sorts by winrate.
- Test clicking same header toggles sort direction.
- Test winrate bar color: green > 55%, yellow 45-55%, red < 45%.

**SearchBar.test.tsx**:
- Test renders input field.
- Test typing triggers search (debounced).
- Test dropdown shows results.
- Test clicking result navigates to player page.
- Test dropdown closes on outside click.

**Skeleton.test.tsx**:
- Test renders with correct dimensions.
- Test animation class is applied.

**ErrorState.test.tsx**:
- Test renders error message.
- Test retry button calls onRetry callback.
- Test retry button not rendered when onRetry is not provided.

### Test Data
Create test fixtures in `src/test/fixtures.ts` with sample data:
- `mockPlayer`: Sample player object.
- `mockMatchSummaries`: Array of 3-5 match summaries with varied results.
- `mockHeroStats`: Array of hero stats with varied winrates.
- `mockDashboard`: Complete dashboard data.
- `mockMatchDetail`: Full match detail with 10 players.

### Testing Patterns
- Use `render(<Component />)` from React Testing Library.
- Wrap components that need Router in `<MemoryRouter>`.
- Wrap components that need Query in `<QueryClientProvider>`.
- Mock API hooks using `vi.mock()`.
- Use `screen.getByText()`, `screen.getByRole()`, `screen.getAllByRole()` for assertions.
- Use `fireEvent.click()` and `fireEvent.change()` for user interactions.
- Use `waitFor()` for async assertions.

### Acceptance Criteria
- `npm test` runs all tests and passes.
- At least the following test counts: KPI (6 tests), Matches table (5 tests), Heroes table (4 tests), Search (4 tests).
- Tests verify both rendering and user interaction.
- No tests rely on actual API calls (all mocked).

---

## Task 9: Integration + Docker Compose Verification

**Dependencies**: ALL previous tasks (1-8)

**Goal**: Verify the entire application works end-to-end via Docker Compose. Fix any integration issues.

### Files to Potentially Modify

```
docker-compose.yml
backend/Dockerfile
frontend/Dockerfile
frontend/nginx.conf
backend/src/main/resources/application-docker.yml
```

### Verification Steps

**Step 1: Docker Compose builds and starts**
```bash
docker-compose down -v
docker-compose up --build -d
```
- Verify all 4 containers are running: `docker-compose ps`
- Check logs for errors: `docker-compose logs backend`, `docker-compose logs frontend`
- Wait for backend to be healthy (Flyway migration runs, Spring context loads).

**Step 2: Backend health check**
```bash
curl http://localhost:8080/actuator/health
```
- Should return `{"status":"UP"}` with `db` and `redis` components healthy.

**Step 3: Backend API endpoints**
```bash
# Service stats
curl http://localhost:8080/api/stats

# Search (requires OpenDota API access)
curl "http://localhost:8080/api/search?q=dendi"

# Heroes list
curl http://localhost:8080/api/heroes
```
- Verify JSON responses, correct structure, no errors.

**Step 4: Frontend serves and proxies**
```bash
# Frontend serves HTML
curl http://localhost:3001

# API proxy works through frontend
curl "http://localhost:3001/api/stats"
```
- Frontend should return HTML (SPA shell).
- API proxy should return same JSON as direct backend call.

**Step 5: Full user flow smoke test (manual or scripted)**
1. Open `http://localhost:3001` in browser.
2. Search for a real player (e.g., "Arteezy").
3. Click on a search result -> player profile loads.
4. Dashboard tab: KPI cards, charts, tables render with data.
5. Matches tab: match list loads with pagination.
6. Click a match -> match detail page with team tables and charts.
7. Heroes tab: hero table loads and sorting works.
8. Switch language to RU -> labels change to Russian.
9. Click Refresh -> data reloads (or cooldown toast if too soon).
10. Return to home -> recently viewed shows the player.

**Step 6: Caching verification**
1. Fetch a player profile (first time): check backend logs for OpenDota API call.
2. Fetch same player again: check logs for "Redis HIT" (no OpenDota call).
3. Wait 10+ minutes (or flush Redis): check logs for "Redis MISS", "PostgreSQL HIT".
4. Verify response times are faster on cached requests.

**Step 7: Error handling verification**
1. Fetch non-existent player: should return 404 with error JSON.
2. Rapid refresh button clicks: should show cooldown toast after first success.
3. Invalid match ID: should return 404.

### Common Integration Issues to Watch For
- **CORS**: Backend must allow requests from `http://localhost:3001`. In Docker, nginx proxies so CORS may not be needed, but in dev mode it is.
- **Database connection**: Backend `application-docker.yml` must use `postgres` as hostname (Docker service name), not `localhost`.
- **Redis connection**: Same — use `redis` as hostname in Docker profile.
- **Nginx proxy**: `proxy_pass http://backend:8080/api/;` — the trailing slash matters. Test both with and without.
- **Flyway**: Migration must run before any JPA validation. If entities don't match schema, app won't start.
- **Frontend build**: TypeScript errors will fail the build. Verify `npm run build` succeeds before Docker build.
- **Network between containers**: All services must be on the same Docker network (default compose network).
- **Port conflicts**: Ensure ports 3001, 8080, 5432, 6379 are not already in use on host.
- **Environment variables**: Backend needs `SPRING_PROFILES_ACTIVE=docker` or equivalent.

### Fixes to Apply
- Fix any startup errors in logs.
- Fix any proxy/routing issues.
- Fix any TypeScript build errors.
- Fix any runtime errors visible in browser console.
- Ensure all Docker health checks pass.

### Acceptance Criteria
- `docker-compose up --build` starts all 4 services without errors.
- Frontend accessible at `http://localhost:3001`.
- API calls from frontend successfully reach backend.
- Backend connects to PostgreSQL and Redis.
- Full user flow works: search -> player profile -> dashboard -> matches -> match detail -> heroes.
- Language switching works.
- Caching works (verified via backend logs).
- Error states display correctly for invalid requests.
- All backend tests pass: `docker-compose exec backend mvn test`
- All frontend tests pass: `docker-compose exec frontend npm test` (or run outside Docker)

---

## Task Dependency Graph

```
Task 1 (Infrastructure + Backend Scaffold)
  ├── Task 2 (Backend Services)
  │     └── Task 3 (Controllers + Error Handling + Tests)
  ├── Task 4 (Frontend Scaffold + Common Components)
  │     ├── Task 5 (Home + Player Layout)
  │     │     ├── Task 6 (Player Dashboard)
  │     │     └── Task 7 (Matches, Heroes, Match Detail)
  │     └──────── Task 8 (Frontend Tests) [after Tasks 5-7]
  └── Task 9 (Integration + Docker Compose Verification) [after ALL]
```

**Parallelizable**:
- Tasks 2 and 4 can run in parallel (backend services + frontend scaffold).
- Tasks 6 and 7 can run in parallel (both depend on Task 5 but are independent of each other).

**Sequential**:
- Task 1 must complete before Tasks 2 and 4.
- Task 2 must complete before Task 3.
- Task 4 must complete before Task 5.
- Task 5 must complete before Tasks 6 and 7.
- Tasks 6 and 7 must complete before Task 8.
- All tasks must complete before Task 9.
