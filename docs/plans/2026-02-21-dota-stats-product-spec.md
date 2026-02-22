# Product Specification: Dota Stats by Opus

**Date:** 2026-02-21
**Source:** PROJECT.md (Technical Specification)

---

## 1. User Stories (MoSCoW)

### Must Have

| ID | Story | Acceptance Criteria |
|----|-------|-------------------|
| M1 | As a user, I can search for a Dota player by nickname so I can view their stats. | Dropdown shows results with avatar + nickname. Clicking a result navigates to `/player/:accountId`. |
| M2 | As a user, I can view a player dashboard with KPIs (winrate, matches, avg KDA, form) filtered by 7/30/90 days. | Four KPI cards render correctly for each period. Form arrow reflects last-10 record (up >=7W, right 4-6W, down <=3W). |
| M3 | As a user, I can browse a player's match history with filters (date range, game mode, result) and pagination. | Table shows hero, result (WIN/LOSS colored), K/D/A, GPM, XPM, duration, relative date, mode. 25 per page. Reset Filters clears all. Clicking a row opens match detail. |
| M4 | As a user, I can view a player's hero statistics sorted by any column. | Table with 8 columns sortable on header click. Default sort: Games DESC. Winrate has color-coded progress bar. |
| M5 | As a user, I can view match details with team rosters, items, and gold/XP advantage graphs. | Two team blocks (Radiant/Dire, 5 each) with all columns. Current player row highlighted. Gold and XP advantage line charts with zero-line. |
| M6 | As a user, I can force-refresh a player's data via a Refresh button. | Button triggers cache bypass and re-fetch from OpenDota. Cooldown of 2 minutes prevents spam. Visual feedback during cooldown. |
| M7 | As a user, I see the UI in a dark theme. | All pages use the defined dark palette. No light-theme flash or unstyled content. |
| M8 | As a user, I can switch the interface language between English and Russian. | Language toggle (EN/RU) in header. All UI labels, metrics, roles, error messages translate. Hero names, game modes, and nicknames stay untranslated. |

### Should Have

| ID | Story | Acceptance Criteria |
|----|-------|-------------------|
| S1 | As a user, I can see my 5 most recently viewed player profiles on the home page. | Cards show avatar, nickname, view date. Persists across sessions (localStorage). |
| S2 | As a user, I can see W/L trend and GPM/XPM trend charts on the dashboard. | W/L stacked bar chart with absolute/winrate% toggle. GPM/XPM line chart with GPM/XPM/Both toggle. 3-day intervals matching selected period. |
| S3 | As a user, I can see top heroes, benchmarks, role distribution, peers, and hero synergies on the dashboard. | Top Heroes: up to 10 rows. Benchmarks: 6 cards with "Top X%" badge (gold/blue/grey). Role distribution: horizontal bars. Peers: top 7 with delta vs solo. Synergies: Best/Worst allies (min 5 games). |
| S4 | As a user, I see service statistics on the home page (players tracked, matches in DB, last updated). | Three stat cards render with live data from backend. |
| S5 | As a user, I see the top-5 most viewed players on the home page. | Cards show avatar, nickname, rank. Ordered by view count within the service. |

### Could Have

| ID | Story | Acceptance Criteria |
|----|-------|-------------------|
| C1 | As a user, I see skeleton loading states while data loads. | Every data block shows a skeleton placeholder before content arrives. |
| C2 | As a user, I can retry a failed block without reloading the page. | Each dashboard block has independent error handling with a Retry button. One failed block does not break others. |

### Won't Have (this release)

- User accounts / authentication
- Comparison between two players
- Real-time match tracking
- Mobile-native app
- Premium OpenDota API key integration

---

## 2. Out of Scope

- **Custom themes** beyond the single dark theme
- **Languages** beyond EN and RU
- **Non-OpenDota data sources** (e.g., Stratz, Valve official API)
- **Player-uploaded content** (notes, tags, favorites sync across devices)
- **Push notifications** or alerts
- **SEO / public indexing** (app runs on localhost)
- **Analytics / telemetry** collection

---

## 3. Risks

| Risk | Impact | Mitigation |
|------|--------|------------|
| **OpenDota rate limit (60 req/min)** | Users may hit 429 errors during heavy browsing | Two-tier cache (Redis 10-min TTL + PostgreSQL long-term). Refresh cooldown 2 min. Friendly error message on 429. |
| **OpenDota API downtime or deprecation** | App becomes non-functional for new data | PostgreSQL stores historical data as fallback. Backend returns 502 with clear user message. |
| **Data staleness** | Users may see outdated stats | Refresh button available on every player page. Redis TTL keeps data reasonably fresh. |
| **Large match histories** | Slow page loads for high-activity players | Pagination (25/page). Server-side filtering. Backend caching reduces repeat load times. |
| **Translation coverage gaps** | Partial RU translation degrades experience | All UI strings managed through i18next with complete EN/RU key files. No hardcoded strings. |

---

## 4. Assumptions

- OpenDota free API remains available without authentication and maintains current endpoint structure.
- Users have Docker and Docker Compose installed; the app runs locally on `http://localhost:3001`.
- Steam CDN remains the source for hero icons and is publicly accessible.
- PostgreSQL and Redis run as Docker containers alongside the app (no external infra needed).
- Players have public match data enabled on their Dota profiles (OpenDota limitation).
