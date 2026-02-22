import { useTranslation } from 'react-i18next';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid, Cell } from 'recharts';
import type { RoleData } from '../../../api/types';
import './RoleDistribution.css';

interface Props {
  data: RoleData[];
}

function RoleDistribution({ data }: Props) {
  const { t } = useTranslation();

  const chartData = data.map((r) => ({
    role: r.role,
    games: r.games,
    winrate: r.winrate,
    label: `${r.games} games, ${r.winrate.toFixed(1)}% WR`,
  }));

  return (
    <div className="card role-distribution">
      <h3>{t('player.roleDistribution')}</h3>
      <ResponsiveContainer width="100%" height={200}>
        <BarChart data={chartData} layout="vertical" margin={{ left: 80 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" horizontal={false} />
          <XAxis type="number" stroke="var(--text-secondary)" fontSize={12} />
          <YAxis type="category" dataKey="role" stroke="var(--text-secondary)" fontSize={12} width={75} />
          <Tooltip
            contentStyle={{ background: 'var(--bg-card)', border: '1px solid var(--border)', color: 'var(--text-primary)' }}
            formatter={(_: number, __: string, entry: any) => [entry.payload.label, 'Stats']}
          />
          <Bar dataKey="games" radius={[0, 4, 4, 0]}>
            {chartData.map((_, i) => (
              <Cell key={i} fill="var(--accent-blue)" />
            ))}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}

export default RoleDistribution;
