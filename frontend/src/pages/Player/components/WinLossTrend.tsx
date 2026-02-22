import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';
import type { TrendBucket } from '../../../api/types';
import './WinLossTrend.css';

interface Props {
  data: TrendBucket[];
}

function WinLossTrend({ data }: Props) {
  const { t } = useTranslation();
  const [mode, setMode] = useState<'absolute' | 'winrate'>('absolute');

  const chartData = data.map((b) => ({
    label: b.startDate.slice(5),
    wins: b.wins,
    losses: b.losses,
    winrate: b.winrate,
  }));

  return (
    <div className="card wl-trend">
      <div className="widget-header">
        <h3>{t('player.wlTrend')}</h3>
        <div className="toggle-btns">
          <button className={mode === 'absolute' ? 'active' : ''} onClick={() => setMode('absolute')}>{t('player.absolute')}</button>
          <button className={mode === 'winrate' ? 'active' : ''} onClick={() => setMode('winrate')}>{t('player.winratePercent')}</button>
        </div>
      </div>
      <ResponsiveContainer width="100%" height={250}>
        {mode === 'absolute' ? (
          <BarChart data={chartData}>
            <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
            <XAxis dataKey="label" stroke="var(--text-secondary)" fontSize={12} />
            <YAxis stroke="var(--text-secondary)" fontSize={12} />
            <Tooltip contentStyle={{ background: 'var(--bg-card)', border: '1px solid var(--border)', color: 'var(--text-primary)' }} />
            <Bar dataKey="wins" stackId="a" fill="var(--accent-green)" />
            <Bar dataKey="losses" stackId="a" fill="var(--accent-red)" />
          </BarChart>
        ) : (
          <BarChart data={chartData}>
            <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
            <XAxis dataKey="label" stroke="var(--text-secondary)" fontSize={12} />
            <YAxis stroke="var(--text-secondary)" fontSize={12} domain={[0, 100]} />
            <Tooltip contentStyle={{ background: 'var(--bg-card)', border: '1px solid var(--border)', color: 'var(--text-primary)' }} formatter={(v: number) => `${v.toFixed(1)}%`} />
            <Bar dataKey="winrate" fill="var(--accent-blue)" />
          </BarChart>
        )}
      </ResponsiveContainer>
    </div>
  );
}

export default WinLossTrend;
