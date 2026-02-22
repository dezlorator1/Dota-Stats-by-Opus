import { useState } from 'react';
import { useOutletContext } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useDashboard } from '../../hooks/useApi';
import PeriodFilter from './components/PeriodFilter';
import KpiCards from './components/KpiCards';
import WinLossTrend from './components/WinLossTrend';
import GpmXpmTrend from './components/GpmXpmTrend';
import TopHeroes from './components/TopHeroes';
import Benchmarks from './components/Benchmarks';
import RoleDistribution from './components/RoleDistribution';
import PeersTable from './components/PeersTable';
import HeroSynergies from './components/HeroSynergies';
import Skeleton from '../../components/Skeleton/Skeleton';
import ErrorState from '../../components/ErrorState/ErrorState';
import './Dashboard.css';

function Dashboard() {
  const { t } = useTranslation();
  const { accountId } = useOutletContext<{ accountId: number }>();
  const [days, setDays] = useState(30);
  const { data, isLoading, isError, refetch } = useDashboard(accountId, days);

  if (isLoading) {
    return (
      <div className="dashboard">
        <PeriodFilter days={days} onChange={setDays} />
        <div className="kpi-cards">
          {[1, 2, 3, 4].map((i) => (
            <div key={i} className="card" style={{ padding: 20 }}><Skeleton variant="rect" height={80} /></div>
          ))}
        </div>
      </div>
    );
  }

  if (isError || !data) {
    return (
      <div className="dashboard">
        <PeriodFilter days={days} onChange={setDays} />
        <ErrorState message={t('errors.apiError')} onRetry={refetch} />
      </div>
    );
  }

  const hasGpmXpmData = data.gpmXpmTrend.some((b) => b.avgGpm > 0 || b.avgXpm > 0);
  const hasSynergies = data.bestAllies.length > 0 || data.worstAllies.length > 0;
  const hasBenchmarkData = data.benchmarks.some((b) => b.value > 0);

  return (
    <div className="dashboard">
      <PeriodFilter days={days} onChange={setDays} />
      <KpiCards data={data.kpis} />
      <div className="dashboard-charts-row">
        <WinLossTrend data={data.wlTrend} />
        {hasGpmXpmData && <GpmXpmTrend data={data.gpmXpmTrend} />}
      </div>
      <TopHeroes data={data.topHeroes} />
      {hasBenchmarkData && <Benchmarks data={data.benchmarks} />}
      <RoleDistribution data={data.roleDistribution} />
      <div className="dashboard-bottom-row">
        <PeersTable data={data.peers} />
        {hasSynergies && <HeroSynergies bestAllies={data.bestAllies} worstAllies={data.worstAllies} />}
      </div>
    </div>
  );
}

export default Dashboard;
