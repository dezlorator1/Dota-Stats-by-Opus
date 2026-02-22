import { useTranslation } from 'react-i18next';
import type { HeroStats } from '../../../api/types';
import './TopHeroes.css';

interface Props {
  data: HeroStats[];
}

function getWinrateColor(wr: number): string {
  if (wr > 55) return 'var(--accent-green)';
  if (wr >= 45) return 'var(--accent-gold)';
  return 'var(--accent-red)';
}

function TopHeroes({ data }: Props) {
  const { t } = useTranslation();

  if (data.length === 0) return null;

  return (
    <div className="card top-heroes">
      <h3>{t('player.topHeroes')}</h3>
      <table className="data-table">
        <thead>
          <tr>
            <th>{t('table.hero')}</th>
            <th>{t('table.games')}</th>
            <th>{t('player.winrate')}</th>
            <th>{t('table.kda')}</th>
          </tr>
        </thead>
        <tbody>
          {data.slice(0, 10).map((hero) => (
            <tr key={hero.heroId}>
              <td className="hero-cell">
                <img src={hero.heroIcon} alt="" className="hero-icon" />
                <span>{hero.heroName}</span>
              </td>
              <td>{hero.games}</td>
              <td>
                <div className="winrate-bar-wrapper">
                  <div className="winrate-bar" style={{ width: `${hero.winrate}%`, background: getWinrateColor(hero.winrate) }} />
                  <span className="winrate-text">{hero.winrate.toFixed(1)}%</span>
                </div>
              </td>
              <td>{hero.avgKda.toFixed(2)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default TopHeroes;
