import { useTranslation } from 'react-i18next';
import type { Benchmark } from '../../../api/types';
import './Benchmarks.css';

interface Props {
  data: Benchmark[];
}

function getBadgeClass(pct: number): string {
  if (pct > 80) return 'badge-gold';
  if (pct >= 50) return 'badge-blue';
  return 'badge-grey';
}

function Benchmarks({ data }: Props) {
  const { t } = useTranslation();

  return (
    <div className="benchmarks-section">
      <h3>{t('player.benchmarks')}</h3>
      <div className="benchmarks-grid">
        {data.map((b) => (
          <div key={b.metric} className="card benchmark-card">
            <span className="bm-metric">{b.metric}</span>
            <span className="bm-value">{b.value.toFixed(1)}</span>
            <span className={`bm-badge ${getBadgeClass(b.percentile)}`}>
              Top {Math.round(100 - b.percentile)}%
            </span>
          </div>
        ))}
      </div>
    </div>
  );
}

export default Benchmarks;
