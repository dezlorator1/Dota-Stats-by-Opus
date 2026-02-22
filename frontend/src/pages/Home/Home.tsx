import { useTranslation } from 'react-i18next';
import SearchBar from './SearchBar';
import RecentlyViewed from './RecentlyViewed';
import ServiceStatsCards from './ServiceStatsCards';
import PopularPlayers from './PopularPlayers';
import './Home.css';

function Home() {
  const { t } = useTranslation();

  return (
    <div className="home-page">
      <h1 className="home-title">{t('home.title')}</h1>
      <SearchBar />
      <div className="home-sections">
        <RecentlyViewed />
        <ServiceStatsCards />
        <PopularPlayers />
      </div>
    </div>
  );
}

export default Home;
