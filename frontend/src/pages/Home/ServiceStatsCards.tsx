import { useTranslation } from 'react-i18next';
import { useServiceStats } from '../../hooks/useApi';
import Skeleton from '../../components/Skeleton/Skeleton';
import './ServiceStatsCards.css';

function ServiceStatsCards() {
  const { t } = useTranslation();
  const { data, isLoading } = useServiceStats();

  if (isLoading) {
    return (
      <section className="service-stats">
        <h2>{t('home.serviceStats')}</h2>
        <div className="stats-grid">
          {[1, 2, 3].map((i) => (
            <div key={i} className="card stats-card"><Skeleton variant="rect" height={60} /></div>
          ))}
        </div>
      </section>
    );
  }

  return (
    <section className="service-stats">
      <h2>{t('home.serviceStats')}</h2>
      <div className="stats-grid">
        <div className="card stats-card">
          <span className="stats-value">{data?.playersTracked ?? 0}</span>
          <span className="stats-label">{t('home.playersTracked')}</span>
        </div>
        <div className="card stats-card">
          <span className="stats-value">{data?.matchesInDb ?? 0}</span>
          <span className="stats-label">{t('home.matchesInDb')}</span>
        </div>
        <div className="card stats-card">
          <span className="stats-value">{data?.lastUpdated ? new Date(data.lastUpdated).toLocaleDateString() : '—'}</span>
          <span className="stats-label">{t('home.lastUpdated')}</span>
        </div>
      </div>
    </section>
  );
}

export default ServiceStatsCards;
