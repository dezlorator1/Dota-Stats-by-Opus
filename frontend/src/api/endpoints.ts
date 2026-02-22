import apiClient from './client';
import type {
  Player,
  PlayerSearchResult,
  MatchSummary,
  MatchDetail,
  HeroStats,
  Dashboard,
  ServiceStats,
  Hero,
  PaginatedResponse,
  MatchFilterParams,
} from './types';

export async function searchPlayers(query: string): Promise<PlayerSearchResult[]> {
  const response = await apiClient.get<PlayerSearchResult[]>('/search', {
    params: { q: query },
  });
  return response.data;
}

export async function getPlayer(accountId: number): Promise<Player> {
  const response = await apiClient.get<Player>(`/players/${accountId}`);
  return response.data;
}

export async function refreshPlayer(accountId: number): Promise<Player> {
  const response = await apiClient.post<Player>(`/players/${accountId}/refresh`);
  return response.data;
}

export async function getDashboard(accountId: number, days: number): Promise<Dashboard> {
  const response = await apiClient.get<Dashboard>(`/players/${accountId}/dashboard`, {
    params: { days },
  });
  return response.data;
}

export async function getPlayerMatches(
  accountId: number,
  params: MatchFilterParams
): Promise<PaginatedResponse<MatchSummary>> {
  const response = await apiClient.get<PaginatedResponse<MatchSummary>>(
    `/players/${accountId}/matches`,
    { params }
  );
  return response.data;
}

export async function getPlayerHeroes(accountId: number): Promise<HeroStats[]> {
  const response = await apiClient.get<HeroStats[]>(`/players/${accountId}/heroes`);
  return response.data;
}

export async function getMatchDetail(matchId: number): Promise<MatchDetail> {
  const response = await apiClient.get<MatchDetail>(`/matches/${matchId}`);
  return response.data;
}

export async function getHeroes(): Promise<Hero[]> {
  const response = await apiClient.get<Hero[]>('/heroes');
  return response.data;
}

export async function getServiceStats(): Promise<ServiceStats> {
  const response = await apiClient.get<ServiceStats>('/stats');
  return response.data;
}

export async function getPopularPlayers(): Promise<Player[]> {
  const response = await apiClient.get<Player[]>('/players/popular');
  return response.data;
}

export async function getItemMap(): Promise<Record<number, string>> {
  const response = await apiClient.get<Record<number, string>>('/items');
  return response.data;
}
