import { useTranslation } from 'react-i18next';
import { AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid, ReferenceLine } from 'recharts';
import './AdvantageChart.css';

interface Props {
  data: number[];
  type: 'gold' | 'xp';
}

function AdvantageChart({ data, type }: Props) {
  const { t } = useTranslation();
  const title = type === 'gold' ? t('match.goldAdvantage') : t('match.xpAdvantage');

  const chartData = data.map((val, idx) => ({
    minute: idx,
    value: val,
  }));

  return (
    <div className="card advantage-chart">
      <h3>{title}</h3>
      <ResponsiveContainer width="100%" height={200}>
        <AreaChart data={chartData}>
          <defs>
            <linearGradient id={`gradient-${type}`} x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="var(--accent-green)" stopOpacity={0.3} />
              <stop offset="50%" stopColor="var(--accent-green)" stopOpacity={0} />
              <stop offset="50%" stopColor="var(--accent-red)" stopOpacity={0} />
              <stop offset="100%" stopColor="var(--accent-red)" stopOpacity={0.3} />
            </linearGradient>
          </defs>
          <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
          <XAxis dataKey="minute" stroke="var(--text-secondary)" fontSize={12} label={{ value: 'min', position: 'insideBottomRight', offset: -5, fill: 'var(--text-secondary)' }} />
          <YAxis stroke="var(--text-secondary)" fontSize={12} />
          <Tooltip contentStyle={{ background: 'var(--bg-card)', border: '1px solid var(--border)', color: 'var(--text-primary)' }} />
          <ReferenceLine y={0} stroke="var(--text-secondary)" strokeDasharray="3 3" />
          <Area type="monotone" dataKey="value" stroke="var(--accent-blue)" fill={`url(#gradient-${type})`} strokeWidth={2} />
        </AreaChart>
      </ResponsiveContainer>
    </div>
  );
}

export default AdvantageChart;
