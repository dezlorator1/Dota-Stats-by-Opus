import { useOutletContext } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { usePlayerHeroes } from '../../hooks/useApi';
import HeroesTable from './components/HeroesTable';
import Skeleton from '../../components/Skeleton/Skeleton';
import ErrorState from '../../components/ErrorState/ErrorState';
import './Heroes.css';

function Heroes() {
  const { t } = useTranslation();
  const { accountId } = useOutletContext<{ accountId: number }>();
  const { data, isLoading, isError, refetch } = usePlayerHeroes(accountId);

  if (isLoading) {
    return <div className="heroes-page"><Skeleton variant="rect" height={300} /></div>;
  }

  if (isError) {
    return <div className="heroes-page"><ErrorState message={t('errors.apiError')} onRetry={refetch} /></div>;
  }

  return (
    <div className="heroes-page">
      <HeroesTable data={data || []} />
    </div>
  );
}

export default Heroes;
