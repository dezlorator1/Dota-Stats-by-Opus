import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';
import type { TrendBucket } from '../../../api/types';
import './GpmXpmTrend.css';

interface Props {
  data: TrendBucket[];
}

type Mode = 'gpm' | 'xpm' | 'both';

function GpmXpmTrend({ data }: Props) {
  const { t } = useTranslation();
  const [mode, setMode] = useState<Mode>('both');

  const chartData = data.map((b) => ({
    label: b.startDate.slice(5),
    gpm: Math.round(b.avgGpm),
    xpm: Math.round(b.avgXpm),
  }));

  return (
    <div className="card gpmxpm-trend">
      <div className="widget-header">
        <h3>{t('player.gpmXpmTrend')}</h3>
        <div className="toggle-btns">
          <button className={mode === 'gpm' ? 'active' : ''} onClick={() => setMode('gpm')}>GPM</button>
          <button className={mode === 'xpm' ? 'active' : ''} onClick={() => setMode('xpm')}>XPM</button>
          <button className={mode === 'both' ? 'active' : ''} onClick={() => setMode('both')}>Both</button>
        </div>
      </div>
      <ResponsiveContainer width="100%" height={250}>
        <LineChart data={chartData}>
          <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
          <XAxis dataKey="label" stroke="var(--text-secondary)" fontSize={12} />
          <YAxis stroke="var(--text-secondary)" fontSize={12} />
          <Tooltip contentStyle={{ background: 'var(--bg-card)', border: '1px solid var(--border)', color: 'var(--text-primary)' }} />
          {(mode === 'gpm' || mode === 'both') && <Line type="monotone" dataKey="gpm" stroke="var(--accent-gold)" strokeWidth={2} dot={false} />}
          {(mode === 'xpm' || mode === 'both') && <Line type="monotone" dataKey="xpm" stroke="var(--accent-blue)" strokeWidth={2} dot={false} />}
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}

export default GpmXpmTrend;
