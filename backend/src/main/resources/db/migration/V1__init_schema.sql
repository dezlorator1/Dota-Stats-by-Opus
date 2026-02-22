CREATE TABLE heroes (
    id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    localized_name VARCHAR(100) NOT NULL,
    icon_url VARCHAR(255),
    primary_attr VARCHAR(10),
    attack_type VARCHAR(20),
    roles TEXT,
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE players (
    account_id BIGINT PRIMARY KEY,
    persona_name VARCHAR(255),
    avatar_url VARCHAR(512),
    avatar_full_url VARCHAR(512),
    rank_tier INTEGER,
    profile_url VARCHAR(512),
    view_count INTEGER DEFAULT 0,
    last_fetched_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE matches (
    match_id BIGINT PRIMARY KEY,
    duration_seconds INTEGER,
    start_time BIGINT,
    game_mode INTEGER,
    radiant_win BOOLEAN,
    radiant_gold_adv TEXT,
    radiant_xp_adv TEXT,
    last_fetched_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE match_players (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL REFERENCES matches(match_id),
    account_id BIGINT,
    hero_id INTEGER REFERENCES heroes(id),
    player_slot INTEGER,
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
    items JSONB,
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
