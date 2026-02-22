import { useParams, Outlet } from 'react-router-dom';
import { useEffect } from 'react';
import { usePlayer } from '../../hooks/useApi';
import { useRecentlyViewed } from '../../hooks/useRecentlyViewed';
import PlayerHeader from './PlayerHeader';
import PlayerTabs from './PlayerTabs';
import Skeleton from '../../components/Skeleton/Skeleton';
import ErrorState from '../../components/ErrorState/ErrorState';
import './PlayerLayout.css';

function PlayerLayout() {
  const { accountId } = useParams<{ accountId: string }>();
  const id = Number(accountId);
  const { data: player, isLoading, isError, refetch } = usePlayer(id);
  const { addToRecentlyViewed } = useRecentlyViewed();

  useEffect(() => {
    if (player) {
      addToRecentlyViewed({
        accountId: player.accountId,
        personaName: player.personaName,
        avatarUrl: player.avatarUrl,
      });
    }
  }, [player?.accountId]);

  if (isLoading) {
    return (
      <div className="player-layout">
        <div className="card" style={{ padding: 24 }}>
          <Skeleton variant="rect" height={80} />
        </div>
      </div>
    );
  }

  if (isError || !player) {
    return (
      <div className="player-layout">
        <ErrorState message="Player not found" onRetry={refetch} />
      </div>
    );
  }

  return (
    <div className="player-layout">
      <PlayerHeader player={player} />
      <PlayerTabs accountId={id} />
      <div className="player-content">
        <Outlet context={{ accountId: id, player }} />
      </div>
    </div>
  );
}

export default PlayerLayout;
