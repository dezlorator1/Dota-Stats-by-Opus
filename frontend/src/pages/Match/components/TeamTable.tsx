import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useItemMap } from '../../../hooks/useApi';
import type { MatchPlayer } from '../../../api/types';
import './TeamTable.css';

interface Props {
  players: MatchPlayer[];
  teamName: string;
  isRadiant: boolean;
  highlightAccountId?: number;
}

function TeamTable({ players, teamName, isRadiant, highlightAccountId }: Props) {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { data: itemMap } = useItemMap();

  return (
    <div className="team-table-section">
      <h3 className={isRadiant ? 'team-name-radiant' : 'team-name-dire'}>{teamName}</h3>
      <div className="team-table-wrapper">
        <table className="data-table team-table">
          <thead>
            <tr>
              <th>{t('table.player')}</th>
              <th>{t('table.hero')}</th>
              <th>{t('table.level')}</th>
              <th>{t('table.kda')}</th>
              <th>{t('table.lastHits')}</th>
              <th>{t('table.gpm')}</th>
              <th>{t('table.xpm')}</th>
              <th>{t('table.heroDamage')}</th>
              <th>{t('table.towerDamage')}</th>
              <th>{t('table.items')}</th>
            </tr>
          </thead>
          <tbody>
            {players.map((p) => (
              <tr
                key={`${p.accountId}-${p.heroId}`}
                className={p.accountId === highlightAccountId ? 'highlighted-row' : ''}
              >
                <td
                  className="player-name-cell"
                  onClick={() => p.accountId && navigate(`/player/${p.accountId}`)}
                  style={{ cursor: p.accountId ? 'pointer' : 'default' }}
                >
                  {p.personaName || 'Anonymous'}
                </td>
                <td className="hero-cell">
                  <img src={p.heroIcon} alt="" className="hero-icon" />
                  <span>{p.heroName}</span>
                </td>
                <td>{p.level}</td>
                <td>{p.kills}/{p.deaths}/{p.assists}</td>
                <td>{p.lastHits}</td>
                <td>{p.gpm}</td>
                <td>{p.xpm}</td>
                <td>{p.heroDamage?.toLocaleString()}</td>
                <td>{p.towerDamage?.toLocaleString()}</td>
                <td className="items-cell">
                  {(p.items || []).slice(0, 6).map((itemId, idx) => {
                    const imgUrl = itemId && itemMap ? itemMap[itemId] : null;
                    return (
                      <div key={idx} className={`item-slot ${itemId ? '' : 'empty'}`}>
                        {imgUrl ? (
                          <img src={imgUrl} alt="" />
                        ) : null}
                      </div>
                    );
                  })}
                  {Array.from({ length: Math.max(0, 6 - (p.items?.length || 0)) }).map((_, idx) => (
                    <div key={`empty-${idx}`} className="item-slot empty" />
                  ))}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default TeamTable;
