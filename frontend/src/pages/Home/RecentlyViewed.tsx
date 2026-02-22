import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useRecentlyViewed } from '../../hooks/useRecentlyViewed';
import EmptyState from '../../components/EmptyState/EmptyState';
import './RecentlyViewed.css';

function RecentlyViewed() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { recentlyViewed } = useRecentlyViewed();

  if (recentlyViewed.length === 0) {
    return (
      <section className="recently-viewed">
        <h2>{t('home.recentlyViewed')}</h2>
        <EmptyState message={t('home.noRecentlyViewed')} />
      </section>
    );
  }

  return (
    <section className="recently-viewed">
      <h2>{t('home.recentlyViewed')}</h2>
      <div className="recently-viewed-grid">
        {recentlyViewed.map((item) => (
          <div key={item.accountId} className="rv-card card" onClick={() => navigate(`/player/${item.accountId}`)}>
            <img src={item.avatarUrl} alt="" className="rv-avatar" />
            <div className="rv-info">
              <span className="rv-name">{item.personaName}</span>
              <span className="rv-date">{new Date(item.viewedAt).toLocaleDateString()}</span>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}

export default RecentlyViewed;
