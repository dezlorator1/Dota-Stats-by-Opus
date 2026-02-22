import { useState, useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import type { HeroStats } from '../../../api/types';
import EmptyState from '../../../components/EmptyState/EmptyState';
import './HeroesTable.css';

interface Props {
  data: HeroStats[];
}

type SortField = 'games' | 'winrate' | 'avgKda';

function getWinrateColor(wr: number): string {
  if (wr > 55) return 'var(--accent-green)';
  if (wr >= 45) return 'var(--accent-gold)';
  return 'var(--accent-red)';
}

function HeroesTable({ data }: Props) {
  const { t } = useTranslation();
  const [sortField, setSortField] = useState<SortField>('games');
  const [sortDir, setSortDir] = useState<'asc' | 'desc'>('desc');

  const sorted = useMemo(() => {
    return [...data].sort((a, b) => {
      const av = a[sortField];
      const bv = b[sortField];
      return sortDir === 'desc' ? bv - av : av - bv;
    });
  }, [data, sortField, sortDir]);

  const handleSort = (field: SortField) => {
    if (sortField === field) {
      setSortDir(sortDir === 'desc' ? 'asc' : 'desc');
    } else {
      setSortField(field);
      setSortDir('desc');
    }
  };

  const arrow = (field: SortField) => {
    if (sortField !== field) return '';
    return sortDir === 'desc' ? ' ↓' : ' ↑';
  };

  if (data.length === 0) {
    return <EmptyState message={t('common.noData')} />;
  }

  return (
    <div className="heroes-table-wrapper">
      <table className="data-table heroes-table">
        <thead>
          <tr>
            <th>{t('table.hero')}</th>
            <th className="sortable" onClick={() => handleSort('games')}>{t('table.games')}{arrow('games')}</th>
            <th>{t('table.wins')}</th>
            <th className="sortable" onClick={() => handleSort('winrate')}>{t('player.winrate')}{arrow('winrate')}</th>
            <th className="sortable" onClick={() => handleSort('avgKda')}>{t('table.kda')}{arrow('avgKda')}</th>
          </tr>
        </thead>
        <tbody>
          {sorted.map((hero) => (
            <tr key={hero.heroId}>
              <td className="hero-cell">
                <img src={hero.heroIcon} alt="" className="hero-icon" />
                <span>{hero.heroName}</span>
              </td>
              <td>{hero.games}</td>
              <td>{hero.wins}</td>
              <td>
                <div className="winrate-bar-wrapper">
                  <div className="winrate-bar" style={{ width: `${hero.winrate}%`, background: getWinrateColor(hero.winrate) }} />
                  <span className="winrate-text">{hero.winrate.toFixed(1)}%</span>
                </div>
              </td>
              <td>{hero.avgKda > 0 ? hero.avgKda.toFixed(2) : '-'}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default HeroesTable;
