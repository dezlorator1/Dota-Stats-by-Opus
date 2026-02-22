import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { formatDuration, formatFullDate } from '../../../utils/formatters';
import './MatchHeader.css';

interface Props {
  radiantWin: boolean;
  durationSeconds: number;
  startTime: number;
  gameMode: string;
}

function MatchHeader({ radiantWin, durationSeconds, startTime, gameMode }: Props) {
  const { t } = useTranslation();
  const navigate = useNavigate();

  return (
    <div className="match-header">
      <button className="btn-back" onClick={() => navigate(-1)}>&larr; {t('common.back')}</button>
      <h1 className={`match-result ${radiantWin ? 'radiant' : 'dire'}`}>
        {radiantWin ? t('match.radiantVictory') : t('match.direVictory')}
      </h1>
      <div className="match-meta">
        <span>{t('match.duration')}: {formatDuration(durationSeconds)}</span>
        <span>{formatFullDate(startTime)}</span>
        <span>{gameMode}</span>
      </div>
    </div>
  );
}

export default MatchHeader;
