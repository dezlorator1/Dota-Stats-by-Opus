import { useState, useCallback } from 'react';

interface RecentlyViewedItem {
  accountId: number;
  personaName: string;
  avatarUrl: string;
  viewedAt: number;
}

const STORAGE_KEY = 'dota_stats_recently_viewed';
const MAX_ITEMS = 5;

function readFromStorage(): RecentlyViewedItem[] {
  try {
    const data = localStorage.getItem(STORAGE_KEY);
    return data ? JSON.parse(data) : [];
  } catch {
    return [];
  }
}

export function useRecentlyViewed() {
  const [items, setItems] = useState<RecentlyViewedItem[]>(readFromStorage);

  const addToRecentlyViewed = useCallback(
    (player: { accountId: number; personaName: string; avatarUrl: string }) => {
      const newItem: RecentlyViewedItem = {
        accountId: player.accountId,
        personaName: player.personaName,
        avatarUrl: player.avatarUrl,
        viewedAt: Date.now(),
      };
      const updated = [newItem, ...items.filter((i) => i.accountId !== player.accountId)].slice(0, MAX_ITEMS);
      localStorage.setItem(STORAGE_KEY, JSON.stringify(updated));
      setItems(updated);
    },
    [items]
  );

  return { recentlyViewed: items, addToRecentlyViewed };
}
