import { useTranslation } from 'react-i18next';
import './PeriodFilter.css';

interface Props {
  days: number;
  onChange: (days: number) => void;
}

function PeriodFilter({ days, onChange }: Props) {
  const { t } = useTranslation();
  const options = [7, 30, 90];

  return (
    <div className="period-filter">
      {options.map((d) => (
        <button
          key={d}
          className={`period-btn ${days === d ? 'active' : ''}`}
          onClick={() => onChange(d)}
        >
          {t(`period.${d}days`)}
        </button>
      ))}
    </div>
  );
}

export default PeriodFilter;
