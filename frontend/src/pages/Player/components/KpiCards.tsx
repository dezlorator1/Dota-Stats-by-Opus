import { useTranslation } from 'react-i18next';
import type { KpiData } from '../../../api/types';
import './KpiCards.css';

interface Props {
  data: KpiData;
}

function KpiCards({ data }: Props) {
  const { t } = useTranslation();
  const winrateColor = data.winrate >= 50 ? 'var(--accent-green)' : 'var(--accent-red)';

  const formTotal = data.formWins + data.formLosses;
  let formArrow = '→';
  let formColor = 'var(--accent-gold)';
  if (data.formWins >= 7) {
    formArrow = '↑';
    formColor = 'var(--accent-green)';
  } else if (data.formWins <= 3 && formTotal > 0) {
    formArrow = '↓';
    formColor = 'var(--accent-red)';
  }

  return (
    <div className="kpi-cards">
      <div className="card kpi-card">
        <span className="kpi-label">{t('player.winrate')}</span>
        <span className="kpi-value" style={{ color: winrateColor }}>{data.winrate.toFixed(1)}%</span>
        <span className="kpi-sub">{data.wins}W {data.losses}L</span>
      </div>
      <div className="card kpi-card">
        <span className="kpi-label">{t('player.matches')}</span>
        <span className="kpi-value">{data.matches}</span>
      </div>
      <div className="card kpi-card">
        <span className="kpi-label">{t('player.avgKda')}</span>
        <span className="kpi-value">{data.avgKda.toFixed(2)}</span>
      </div>
      <div className="card kpi-card">
        <span className="kpi-label">{t('player.form')}</span>
        <span className="kpi-value form-arrow" style={{ color: formColor }}>{formArrow}</span>
        <span className="kpi-sub">{data.formWins}W {data.formLosses}L last {formTotal}</span>
      </div>
    </div>
  );
}

export default KpiCards;
