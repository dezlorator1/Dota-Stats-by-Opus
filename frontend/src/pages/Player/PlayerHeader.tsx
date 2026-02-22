import { useTranslation } from 'react-i18next';
import { useRefreshPlayer } from '../../hooks/useApi';
import { useToast } from '../../components/Toast/ToastContext';
import { getRankName } from '../../utils/formatters';
import type { Player } from '../../api/types';
import './PlayerHeader.css';

interface Props {
  player: Player;
}

function PlayerHeader({ player }: Props) {
  const { t } = useTranslation();
  const refreshMutation = useRefreshPlayer();
  const { showToast } = useToast();

  const handleRefresh = () => {
    refreshMutation.mutate(player.accountId, {
      onSuccess: () => showToast(t('common.refreshSuccess'), 'success'),
      onError: (err: any) => {
        const status = err?.response?.status;
        if (status === 429) {
          showToast(t('errors.rateLimited'), 'error');
        } else {
          showToast(t('errors.apiError'), 'error');
        }
      },
    });
  };

  return (
    <div className="player-header card">
      <img src={player.avatarFullUrl || player.avatarUrl} alt="" className="player-avatar" />
      <div className="player-info">
        <h1 className="player-name">{player.personaName}</h1>
        <span className="player-rank">{getRankName(player.rankTier)}</span>
      </div>
      <button className="btn-refresh" onClick={handleRefresh} disabled={refreshMutation.isPending}>
        {refreshMutation.isPending ? '...' : t('common.refresh')}
      </button>
    </div>
  );
}

export default PlayerHeader;
