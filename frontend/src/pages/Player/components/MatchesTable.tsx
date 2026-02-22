import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { formatDuration, formatRelativeDate, formatFullDate } from '../../../utils/formatters';
import type { MatchSummary } from '../../../api/types';
import Skeleton from '../../../components/Skeleton/Skeleton';
import EmptyState from '../../../components/EmptyState/EmptyState';
import './MatchesTable.css';

interface Props {
  data: MatchSummary[] | undefined;
  isLoading: boolean;
  accountId: number;
}

function MatchesTable({ data, isLoading, accountId }: Props) {
  const { t } = useTranslation();
  const navigate = useNavigate();

  if (isLoading) {
    return (
      <div className="matches-table-wrapper">
        {[1, 2, 3, 4, 5].map((i) => (
          <div key={i} style={{ marginBottom: 8 }}><Skeleton variant="rect" height={40} /></div>
        ))}
      </div>
    );
  }

  if (!data || data.length === 0) {
    return <EmptyState message={t('common.noData')} />;
  }

  return (
    <div className="matches-table-wrapper">
      <table className="data-table matches-table">
        <thead>
          <tr>
            <th>{t('table.hero')}</th>
            <th>{t('table.result')}</th>
            <th>{t('table.kda')}</th>
            <th>{t('table.gpm')}</th>
            <th>{t('table.xpm')}</th>
            <th>{t('table.duration')}</th>
            <th>{t('table.date')}</th>
            <th>{t('table.mode')}</th>
          </tr>
        </thead>
        <tbody>
          {data.map((match) => (
            <tr key={match.matchId} className="clickable-row" onClick={() => navigate(`/match/${match.matchId}?from=${accountId}`)}>
              <td className="hero-cell">
                <img src={match.heroIcon} alt="" className="hero-icon" />
                <span>{match.heroName}</span>
              </td>
              <td>
                <span className={match.win ? 'result-win' : 'result-loss'}>
                  {match.win ? 'WIN' : 'LOSS'}
                </span>
              </td>
              <td>{match.kills}/{match.deaths}/{match.assists}</td>
              <td>{match.gpm ?? '-'}</td>
              <td>{match.xpm ?? '-'}</td>
              <td>{formatDuration(match.durationSeconds)}</td>
              <td title={formatFullDate(match.startTime)}>{formatRelativeDate(match.startTime)}</td>
              <td>{match.gameMode}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default MatchesTable;
