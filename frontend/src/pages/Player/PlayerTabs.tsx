import { NavLink } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import './PlayerTabs.css';

interface Props {
  accountId: number;
}

function PlayerTabs({ accountId }: Props) {
  const { t } = useTranslation();

  return (
    <nav className="player-tabs">
      <NavLink to={`/player/${accountId}`} end className={({ isActive }) => isActive ? 'tab active' : 'tab'}>
        {t('player.dashboard')}
      </NavLink>
      <NavLink to={`/player/${accountId}/matches`} className={({ isActive }) => isActive ? 'tab active' : 'tab'}>
        {t('player.matches')}
      </NavLink>
      <NavLink to={`/player/${accountId}/heroes`} className={({ isActive }) => isActive ? 'tab active' : 'tab'}>
        {t('player.heroes')}
      </NavLink>
    </nav>
  );
}

export default PlayerTabs;
