import { useTranslation } from 'react-i18next';
import type { MatchFilterParams } from '../../../api/types';
import './MatchFilters.css';

interface Props {
  filters: MatchFilterParams;
  onChange: (filters: MatchFilterParams) => void;
  onReset: () => void;
}

function MatchFilters({ filters, onChange, onReset }: Props) {
  const { t } = useTranslation();

  const update = (patch: Partial<MatchFilterParams>) => {
    onChange({ ...filters, ...patch, page: 0 });
  };

  return (
    <div className="match-filters">
      <div className="filter-group">
        <label>{t('filters.dateFrom')}</label>
        <input type="date" value={filters.dateFrom || ''} onChange={(e) => update({ dateFrom: e.target.value || undefined })} />
      </div>
      <div className="filter-group">
        <label>{t('filters.dateTo')}</label>
        <input type="date" value={filters.dateTo || ''} onChange={(e) => update({ dateTo: e.target.value || undefined })} />
      </div>
      <div className="filter-group">
        <label>{t('filters.gameMode')}</label>
        <select value={filters.gameMode || ''} onChange={(e) => update({ gameMode: e.target.value || undefined })}>
          <option value="">{t('filters.all')}</option>
          <option value="1">All Pick</option>
          <option value="22">Ranked All Pick</option>
          <option value="2">Captains Mode</option>
          <option value="23">Turbo</option>
          <option value="3">Random Draft</option>
        </select>
      </div>
      <div className="filter-group">
        <label>{t('filters.result')}</label>
        <select value={filters.result || ''} onChange={(e) => update({ result: e.target.value || undefined })}>
          <option value="">{t('filters.all')}</option>
          <option value="win">{t('filters.win')}</option>
          <option value="loss">{t('filters.loss')}</option>
        </select>
      </div>
      <button className="btn-reset" onClick={onReset}>{t('common.resetFilters')}</button>
    </div>
  );
}

export default MatchFilters;
