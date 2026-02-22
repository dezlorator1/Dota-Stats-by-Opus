import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  searchPlayers,
  getPlayer,
  getDashboard,
  getPlayerMatches,
  getPlayerHeroes,
  getMatchDetail,
  getServiceStats,
  getPopularPlayers,
  refreshPlayer,
  getItemMap,
} from '../api/endpoints';
import type { MatchFilterParams } from '../api/types';

export function useSearchPlayers(query: string) {
  return useQuery({
    queryKey: ['searchPlayers', query],
    queryFn: () => searchPlayers(query),
    enabled: query.length >= 2,
    staleTime: 30 * 1000,
  });
}

export function usePlayer(accountId: number) {
  return useQuery({
    queryKey: ['player', accountId],
    queryFn: () => getPlayer(accountId),
    enabled: !!accountId,
  });
}

export function useDashboard(accountId: number, days: number) {
  return useQuery({
    queryKey: ['dashboard', accountId, days],
    queryFn: () => getDashboard(accountId, days),
    enabled: !!accountId,
  });
}

export function usePlayerMatches(accountId: number, params: MatchFilterParams) {
  return useQuery({
    queryKey: ['playerMatches', accountId, params],
    queryFn: () => getPlayerMatches(accountId, params),
    enabled: !!accountId,
  });
}

export function usePlayerHeroes(accountId: number) {
  return useQuery({
    queryKey: ['playerHeroes', accountId],
    queryFn: () => getPlayerHeroes(accountId),
    enabled: !!accountId,
  });
}

export function useMatchDetail(matchId: number) {
  return useQuery({
    queryKey: ['matchDetail', matchId],
    queryFn: () => getMatchDetail(matchId),
    enabled: !!matchId,
  });
}

export function useServiceStats() {
  return useQuery({
    queryKey: ['serviceStats'],
    queryFn: getServiceStats,
    staleTime: 60 * 1000,
  });
}

export function usePopularPlayers() {
  return useQuery({
    queryKey: ['popularPlayers'],
    queryFn: getPopularPlayers,
    staleTime: 60 * 1000,
  });
}

export function useItemMap() {
  return useQuery({
    queryKey: ['itemMap'],
    queryFn: getItemMap,
    staleTime: 24 * 60 * 60 * 1000,
  });
}

export function useRefreshPlayer() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (accountId: number) => refreshPlayer(accountId),
    onSuccess: (_data, accountId) => {
      queryClient.invalidateQueries({ queryKey: ['player', accountId] });
      queryClient.invalidateQueries({ queryKey: ['dashboard', accountId] });
      queryClient.invalidateQueries({ queryKey: ['playerMatches', accountId] });
      queryClient.invalidateQueries({ queryKey: ['playerHeroes', accountId] });
    },
  });
}
