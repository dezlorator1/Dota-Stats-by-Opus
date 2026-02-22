export interface Player {
  accountId: number;
  personaName: string;
  avatarUrl: string;
  avatarFullUrl: string;
  rankTier: number | null;
  profileUrl: string;
  viewCount: number;
}

export interface PlayerSearchResult {
  accountId: number;
  personaName: string;
  avatarUrl: string;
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
  gpm: number | null;
  xpm: number | null;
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
  heroHealing: number;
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

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export interface MatchFilterParams {
  page?: number;
  size?: number;
  dateFrom?: string;
  dateTo?: string;
  gameMode?: string;
  result?: string;
}

export interface Hero {
  id: number;
  name: string;
  localizedName: string;
  iconUrl: string;
  primaryAttr: string;
  attackType: string;
  roles: string;
}
