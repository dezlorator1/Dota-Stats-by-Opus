# Design Document: Dota Stats by Opus

## Goal
Build a fullstack web application that displays Dota 2 player statistics fetched from OpenDota API, with caching, dark theme, and bilingual support (EN/RU).

## Problem Statement
Dota 2 players want a clean, fast dashboard to view their match statistics, hero performance, and trends without navigating complex APIs directly. The application provides a user-friendly interface with caching to respect API rate limits.

## Affected Area
Greenfield project — entire codebase will be created from scratch.

## Constraints
- OpenDota API free tier: ~60 req/min, no API key
- Must run via Docker Compose on localhost:3001
- Two-layer cache: Redis (TTL 10 min) + PostgreSQL (persistent)
- Refresh cooldown: 2 minutes per player
- Tech stack is fixed (Java 17/Spring Boot 3, React 18/TypeScript/Vite)

## Success Criteria
1. All 5 pages render correctly with data from OpenDota API
2. Caching works (Redis → PostgreSQL → OpenDota API fallback chain)
3. Dark theme with specified color palette
4. EN/RU language switching works
5. All tables, charts, and KPI cards display correctly
6. Docker Compose starts the entire stack with one command
7. Backend unit + integration tests pass
8. Frontend component tests pass
9. Error states, loading states, empty states all handled

## Architecture Overview

### Backend (Java/Spring Boot)
- REST API serving aggregated data to frontend
- Service layer: caching logic, data aggregation, OpenDota API client
- PostgreSQL: persistent storage of player profiles, matches, heroes data
- Redis: short-term cache with 10-min TTL
- Global error handling via @ControllerAdvice

### Frontend (React/TypeScript/Vite)
- SPA with React Router v6
- TanStack Query v5 for data fetching/caching
- Recharts for charts
- i18next for internationalization
- Axios for HTTP client
- Dark theme via CSS custom properties

### Infrastructure
- Docker Compose: 4 services (postgres, redis, backend, frontend)
- Frontend served via Vite dev server (or nginx in prod) on port 3001
- Backend on port 8080 (internal)
