# Dota Stats by Opus

Fullstack-приложение для просмотра статистики игроков Dota 2. Данные загружаются из [OpenDota API](https://docs.opendota.com/) и кешируются в PostgreSQL и Redis.

## Стек технологий

| Слой | Технологии |
|------|-----------|
| Backend | Java 17, Spring Boot 3.2, Spring Data JPA, Flyway, Redis Cache |
| Frontend | React 18, TypeScript, Vite 5, React Router 6, TanStack Query 5, Recharts, i18next |
| БД | PostgreSQL 15 |
| Кеш | Redis 7 |
| Инфра | Docker, Docker Compose, nginx |

## Быстрый старт

```bash
docker-compose up --build
```

Приложение будет доступно на **http://localhost:3001**.

Порты:
- `3001` — frontend (nginx)
- `8080` — backend API
- `5433` — PostgreSQL (маппинг на хост)
- `6380` — Redis (маппинг на хост)

## Страницы

| Маршрут | Описание |
|---------|----------|
| `/` | Главная — поиск игрока, недавно просмотренные, статистика сервиса, популярные игроки |
| `/player/:id` | Дашборд игрока — KPI, графики W/L и GPM/XPM, топ-герои, бенчмарки, роли, пиры, синергии |
| `/player/:id/matches` | Матчи — таблица с фильтрами (период, режим, результат), пагинация |
| `/player/:id/heroes` | Герои — таблица с сортировкой по столбцам |
| `/match/:id` | Детали матча — составы Radiant/Dire, предметы, графики нетворта и опыта |

## Возможности

- Тёмная тема
- Локализация EN / RU (переключатель в хедере)
- Кеширование: Redis (TTL 10 мин) + PostgreSQL (долгосрочно)
- Кнопка Refresh с cooldown 2 мин
- Skeleton loading, error states, toast-уведомления
- Иконки героев с CDN Steam, иконки предметов через OpenDota CDN

## Структура проекта

```
├── backend/
│   ├── src/main/java/com/dotastats/
│   │   ├── controller/      # REST-контроллеры
│   │   ├── service/         # Бизнес-логика, OpenDota клиент
│   │   ├── entity/          # JPA-сущности
│   │   ├── repository/      # Spring Data JPA репозитории
│   │   ├── dto/             # DTO для OpenDota API и ответов
│   │   ├── exception/       # Глобальная обработка ошибок
│   │   └── config/          # Redis, CORS, Web конфигурация
│   ├── src/main/resources/
│   │   ├── db/migration/    # Flyway миграции
│   │   └── application*.yml # Конфигурация профилей
│   └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── pages/           # Страницы (Home, Player, Match)
│   │   ├── components/      # Общие компоненты (Header, Search, Toast)
│   │   ├── api/             # API клиент, типы, эндпоинты
│   │   ├── hooks/           # React Query хуки
│   │   ├── i18n/            # Переводы EN/RU
│   │   └── styles/          # Глобальные стили
│   ├── nginx.conf
│   └── Dockerfile
└── docker-compose.yml
```

## Разработка

### Backend (без Docker)

```bash
cd backend
mvn spring-boot:run
```

Требуется запущенный PostgreSQL на `localhost:5432` и Redis на `localhost:6379`.

### Frontend (без Docker)

```bash
cd frontend
npm install
npm run dev
```

Dev-сервер запустится на `http://localhost:5173` с проксированием API на `localhost:8080`.

### Тесты

```bash
# Backend
cd backend
mvn test

# Frontend
cd frontend
npm test
```

## API

Все эндпоинты доступны по префиксу `/api`:

| Метод | Путь | Описание |
|-------|------|----------|
| GET | `/api/search?q=` | Поиск игроков по нику |
| GET | `/api/players/:id` | Профиль игрока |
| POST | `/api/players/:id/refresh` | Принудительное обновление данных |
| GET | `/api/players/:id/dashboard?days=` | Дашборд (KPI, графики, бенчмарки) |
| GET | `/api/players/:id/matches` | Матчи (с фильтрами и пагинацией) |
| GET | `/api/players/:id/heroes` | Статистика по героям |
| GET | `/api/matches/:id` | Детали матча |
| GET | `/api/heroes` | Список героев |
| GET | `/api/items` | Маппинг ID предметов → URL иконок |
| GET | `/api/stats` | Статистика сервиса |
| GET | `/api/players/popular` | Популярные игроки |

## OpenDota API

Используется бесплатная версия без API-ключа. Лимит ~60 запросов/мин. При получении HTTP 429 пользователю показывается сообщение об ошибке.

## Лицензия

MIT
