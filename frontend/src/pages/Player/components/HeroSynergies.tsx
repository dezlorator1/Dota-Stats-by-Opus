import { useTranslation } from 'react-i18next';
import type { HeroSynergy } from '../../../api/types';
import './HeroSynergies.css';

interface Props {
  bestAllies: HeroSynergy[];
  worstAllies: HeroSynergy[];
}

function SynergyTable({ title, data }: { title: string; data: HeroSynergy[] }) {
  const { t } = useTranslation();

  return (
    <div className="synergy-half">
      <h4>{title}</h4>
      <table className="data-table">
        <thead>
          <tr>
            <th>{t('table.hero')}</th>
            <th>{t('table.games')}</th>
            <th>{t('player.winrate')}</th>
          </tr>
        </thead>
        <tbody>
          {data.map((hero) => (
            <tr key={hero.heroId}>
              <td className="hero-cell">
                <img src={hero.heroIcon} alt="" className="hero-icon" />
                <span>{hero.heroName}</span>
              </td>
              <td>{hero.games}</td>
              <td style={{ color: hero.winrate >= 50 ? 'var(--accent-green)' : 'var(--accent-red)' }}>
                {hero.winrate.toFixed(1)}%
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function HeroSynergies({ bestAllies, worstAllies }: Props) {
  const { t } = useTranslation();

  return (
    <div className="card hero-synergies">
      <h3>{t('player.heroSynergies')}</h3>
      <div className="synergies-grid">
        <SynergyTable title={t('player.bestAllies')} data={bestAllies} />
        <SynergyTable title={t('player.worstAllies')} data={worstAllies} />
      </div>
    </div>
  );
}

export default HeroSynergies;
