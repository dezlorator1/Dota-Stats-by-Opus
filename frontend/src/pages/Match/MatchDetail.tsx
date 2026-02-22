import { useParams, useSearchParams } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useMatchDetail } from '../../hooks/useApi';
import MatchHeader from './components/MatchHeader';
import TeamTable from './components/TeamTable';
import AdvantageChart from './components/AdvantageChart';
import Skeleton from '../../components/Skeleton/Skeleton';
import ErrorState from '../../components/ErrorState/ErrorState';
import './MatchDetail.css';

function MatchDetail() {
  const { t } = useTranslation();
  const { matchId } = useParams<{ matchId: string }>();
  const [searchParams] = useSearchParams();
  const highlightAccountId = searchParams.get('from') ? Number(searchParams.get('from')) : undefined;
  const { data, isLoading, isError, refetch } = useMatchDetail(Number(matchId));

  if (isLoading) {
    return (
      <div className="match-detail">
        <Skeleton variant="rect" height={120} />
        <Skeleton variant="rect" height={300} />
      </div>
    );
  }

  if (isError || !data) {
    return (
      <div className="match-detail">
        <ErrorState message={t('errors.apiError')} onRetry={refetch} />
      </div>
    );
  }

  const radiantPlayers = data.players.filter((p) => p.isRadiant);
  const direPlayers = data.players.filter((p) => !p.isRadiant);

  return (
    <div className="match-detail">
      <MatchHeader
        radiantWin={data.radiantWin}
        durationSeconds={data.durationSeconds}
        startTime={data.startTime}
        gameMode={data.gameMode}
      />
      <TeamTable
        players={radiantPlayers}
        teamName={t('match.radiant')}
        isRadiant={true}
        highlightAccountId={highlightAccountId}
      />
      <TeamTable
        players={direPlayers}
        teamName={t('match.dire')}
        isRadiant={false}
        highlightAccountId={highlightAccountId}
      />
      {data.radiantGoldAdv && data.radiantGoldAdv.length > 0 && (
        <AdvantageChart data={data.radiantGoldAdv} type="gold" />
      )}
      {data.radiantXpAdv && data.radiantXpAdv.length > 0 && (
        <AdvantageChart data={data.radiantXpAdv} type="xp" />
      )}
    </div>
  );
}

export default MatchDetail;
