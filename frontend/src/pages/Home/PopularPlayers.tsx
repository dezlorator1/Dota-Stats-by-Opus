import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { usePopularPlayers } from '../../hooks/useApi';
import Skeleton from '../../components/Skeleton/Skeleton';
import EmptyState from '../../components/EmptyState/EmptyState';
import { getRankName } from '../../utils/formatters';
import './PopularPlayers.css';

function PopularPlayers() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { data, isLoading } = usePopularPlayers();

  if (isLoading) {
    return (
      <section className="popular-players">
        <h2>{t('home.popularPlayers')}</h2>
        <div className="popular-grid">
          {[1, 2, 3, 4, 5].map((i) => (
            <div key={i} className="card popular-card"><Skeleton variant="rect" height={60} /></div>
          ))}
        </div>
      </section>
    );
  }

  if (!data || data.length === 0) {
    return (
      <section className="popular-players">
        <h2>{t('home.popularPlayers')}</h2>
        <EmptyState message={t('common.noData')} />
      </section>
    );
  }

  return (
    <section className="popular-players">
      <h2>{t('home.popularPlayers')}</h2>
      <div className="popular-grid">
        {data.map((player) => (
          <div key={player.accountId} className="card popular-card" onClick={() => navigate(`/player/${player.accountId}`)}>
            <img src={player.avatarUrl} alt="" className="popular-avatar" />
            <div className="popular-info">
              <span className="popular-name">{player.personaName}</span>
              <span className="popular-rank">{getRankName(player.rankTier)}</span>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}

export default PopularPlayers;
