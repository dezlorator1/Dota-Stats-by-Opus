# Техническое задание: Dota Stats by Opus

## Стек технологий

- **Backend**: Java 17+, Maven, Spring Boot 3.x
- **Frontend**: Node.js 20+, React 18, TypeScript, Vite, React Router v6, Recharts, TanStack Query v5, i18next, Axios
- **База данных**: PostgreSQL 15
- **Кеш**: Redis 7
- **Инфраструктура**: Docker, Docker Compose
- **Источник данных**: OpenDota API (`https://api.opendota.com/api`)

Приложение запускается через Docker Compose и доступно на `http://localhost:3001`.

---

## Общие требования

- Данные из OpenDota API кешируются в PostgreSQL (долгосрочно) и Redis (TTL 10 минут)
- На каждой странице игрока есть кнопка **Refresh** для принудительного обновления данных
- Тёмная тема интерфейса обязательна
- В шапке каждой страницы: кнопка возврата на главную, переключатель языка **EN / RU**
- Переводятся на русский: все элементы UI, метрики, названия ролей, сообщения об ошибках
- Не переводятся: режимы игры, названия героев, никнеймы игроков
- Иконки героев — с CDN Steam

---

## Страницы и маршруты

| Маршрут | Страница |
|---|---|
| `/` | Главная |
| `/player/:accountId` | Дашборд игрока |
| `/player/:accountId/matches` | Матчи игрока |
| `/player/:accountId/heroes` | Герои игрока |
| `/match/:matchId` | Страница матча |

---

## Главная страница (`/`)

Название приложения: **Dota Stats by Opus**.

1. **Поиск игрока** — поле ввода никнейма, результаты появляются в dropdown (аватарка, никнейм). Клик — переход на профиль
2. **Recently Viewed** — последние 5 просмотренных профилей (хранятся в localStorage). Карточка: аватарка, никнейм, дата просмотра
3. **Статистика сервиса** — три плашки: Players Tracked, Matches in DB, Last Updated
4. **Популярные игроки** — топ-5 игроков по количеству просмотров в сервисе. Карточка: аватарка, никнейм, ранг

---

## Layout страниц игрока

На всех страницах `/player/:accountId/*`:
- Шапка: аватарка, никнейм, ранг, кнопка Refresh
- Вкладки: **Dashboard** | **Matches** | **Heroes**

---

## Дашборд игрока (`/player/:accountId`)

Глобальный фильтр периода: **7 / 30 / 90 дней**.

### KPI Cards — 4 карточки в ряд
- **Winrate** — процент побед + абсолютный W/L
- **Matches** — количество матчей за период
- **Avg KDA** — среднее (kills + assists) / deaths
- **Form** — оценка по последним 10 матчам: стрелка вверх (≥7 побед), вправо (4–6), вниз (≤3). Подпись: "7W 3L last 10"

### W-L Trend — stacked bar chart
- Интервалы по 3 дня, победы зелёным / поражения красным
- Переключатель: **Absolute / Winrate %**

### GPM / XPM Trend — line chart
- Те же временные интервалы, GPM жёлтым / XPM синим
- Переключатель: **GPM / XPM / Both**

### Top Heroes — таблица до 10 строк
Колонки: Hero | Games | Winrate | KDA | GPM | XPM
- Иконка героя + имя, прогресс-бар винрейта (зелёный >55%, жёлтый 45–55%, красный <45%)

### Benchmarks — 6 карточек
Метрики: GPM, XPM, Hero Damage/min, Healing/min, Tower Damage/min, Last Hits/min.
Каждая карточка: метрика, среднее значение, бейдж "Top X%".
Цвет бейджа: золотой >80%, синий 50–79%, серый <50%.

### Role Distribution — горизонтальный bar chart
Роли: Safe Lane / Mid / Off Lane / Soft Support / Hard Support. По каждой: матчей + винрейт.

### Peers — таблица топ-7
Колонки: Player | Games Together | Winrate Together | Δ vs Solo Winrate.
Аватарки, клик → профиль игрока.

### Hero Synergies — две таблицы рядом
**Best Allies** / **Worst Allies**, топ-5 героев-союзников (минимум 5 матчей).
Колонки: Hero | Games | Winrate.

---

## Матчи игрока (`/player/:accountId/matches`)

### Фильтры
- Период (date picker от / до)
- Game Mode (dropdown)
- Result (All / Win / Loss)
- Кнопка Reset Filters

### Таблица
Колонки: Hero | Result | K/D/A | GPM | XPM | Duration | Date | Mode
- Иконка героя (32×32)
- Result: зелёный "WIN" / красный "LOSS"
- Duration: формат "38:24"
- Date: относительная ("2 days ago"), при наведении — полная дата
- Клик на строку → страница матча
- Пагинация: 25 матчей на странице

---

## Герои игрока (`/player/:accountId/heroes`)

Таблица с сортировкой по клику на заголовок столбца (↑↓).
По умолчанию сортировка по Games DESC.

Колонки: Hero | Games | Winrate | KDA | Avg GPM | Avg XPM | Avg Hero Damage | Avg Last Hits

- Иконка героя (32×32) + имя
- Winrate с прогресс-баром

---

## Страница матча (`/match/:matchId`)

### Шапка
- Исход: "Radiant Victory" / "Dire Victory" (крупно, с цветом)
- Длительность, дата, режим игры
- Кнопка "← Back"

### Таблица игроков
Два блока: Radiant и Dire (по 5 игроков).
Колонки: Player | Hero | Level | K/D/A | LH | GPM | XPM | HD | TD | Items
- Клик по игроку → его профиль
- 6 иконок предметов, пустые слоты — заглушка
- Строка текущего игрока (если пришли со страницы игрока) подсвечена

### Граф нетворта — line chart
Одна линия: Gold Advantage для Radiant (положительное = Radiant ведёт). Нулевая линия пунктиром. Ось X — минуты.

### Граф опыта — line chart
Аналогично графу нетворта, но XP Advantage.

---

## UI — цветовая палитра

```
--bg-primary:     #0d1117    /* почти чёрный с синим */
--bg-card:        #161b27    /* тёмно-синий */
--accent-blue:    #5b9cf6    /* основной акцент — синий */
--accent-green:   #4ade80
--accent-red:     #f87171
--accent-gold:    #fbbf24
--text-primary:   #e2e8f0
--text-secondary: #8b9ab5
--border:         #243044
```

- Skeleton loading на каждом блоке
- Error state с кнопкой Retry на каждом блоке
- Empty state для пустых таблиц

---

## OpenDota API — ограничения

Используется **бесплатная версия** OpenDota API без ключа. Лимит: ~60 запросов в минуту.

- Батчить запросы где возможно, не делать параллельные вызовы без необходимости
- Перед каждым запросом к OpenDota проверять наличие актуальных данных в Redis / PostgreSQL
- Кнопка Refresh не должна позволять повторный вызов чаще чем раз в 2 минуты (cooldown)
- При получении HTTP 429 от OpenDota — выдавать пользователю понятное сообщение об ошибке, не крашить приложение

---

## Логирование

- **Backend**: SLF4J + Logback. Уровни: INFO для входящих запросов и обращений к OpenDota, WARN для cache miss, ERROR для исключений
- Каждый запрос к OpenDota API логировать: endpoint, статус ответа, время выполнения
- Логировать попадания/промахи кеша (Redis hit / miss / PostgreSQL fallback)
- **Frontend**: централизованный error boundary, ошибки API логировать в консоль с контекстом (endpoint, статус, accountId)

---

## Тестирование

- **Backend**: JUnit 5 + Mockito. Покрыть unit-тестами сервисный слой (логика кеширования, агрегации дашборда). Интеграционные тесты контроллеров через `@SpringBootTest` + `MockMvc`
- **Frontend**: Vitest + React Testing Library. Тесты на ключевые компоненты: KPI cards, таблица матчей, таблица героев (сортировка), поиск на главной

---

## Обработка ошибок

- **Backend**: глобальный `@ControllerAdvice` с единым форматом ошибки `{ error, message, status, timestamp }`. Отдельные коды для: данные не найдены (404), ошибка OpenDota (502), превышен rate limit (429)
- **Frontend**: каждый блок дашборда независимо обрабатывает свои ошибки — один упавший блок не ломает страницу. Error state с кнопкой Retry на каждом блоке. Глобальный toast для сетевых ошибок
