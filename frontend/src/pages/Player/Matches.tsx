import { useState } from 'react';
import { useOutletContext } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { usePlayerMatches } from '../../hooks/useApi';
import MatchFilters from './components/MatchFilters';
import MatchesTable from './components/MatchesTable';
import Pagination from './components/Pagination';
import ErrorState from '../../components/ErrorState/ErrorState';
import type { MatchFilterParams } from '../../api/types';
import './Matches.css';

const DEFAULT_FILTERS: MatchFilterParams = { page: 0, size: 25 };

function Matches() {
  const { t } = useTranslation();
  const { accountId } = useOutletContext<{ accountId: number }>();
  const [filters, setFilters] = useState<MatchFilterParams>(DEFAULT_FILTERS);
  const { data, isLoading, isError, refetch } = usePlayerMatches(accountId, filters);

  if (isError) {
    return <ErrorState message={t('errors.apiError')} onRetry={refetch} />;
  }

  const totalPages = data ? data.totalPages : 0;

  return (
    <div className="matches-page">
      <MatchFilters
        filters={filters}
        onChange={setFilters}
        onReset={() => setFilters(DEFAULT_FILTERS)}
      />
      <MatchesTable data={data?.content} isLoading={isLoading} accountId={accountId} />
      <Pagination
        currentPage={filters.page || 0}
        totalPages={totalPages}
        onPageChange={(page) => setFilters({ ...filters, page })}
      />
    </div>
  );
}

export default Matches;
