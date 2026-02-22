import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import type { PeerData } from '../../../api/types';
import './PeersTable.css';

interface Props {
  data: PeerData[];
}

function PeersTable({ data }: Props) {
  const { t } = useTranslation();
  const navigate = useNavigate();

  return (
    <div className="card peers-table">
      <h3>{t('player.peers')}</h3>
      <table className="data-table">
        <thead>
          <tr>
            <th>{t('table.player')}</th>
            <th>{t('table.gamesTogether')}</th>
            <th>{t('table.winrateTogether')}</th>
            <th>{t('table.deltaVsSolo')}</th>
          </tr>
        </thead>
        <tbody>
          {data.slice(0, 7).map((peer) => (
            <tr key={peer.accountId} className="clickable-row" onClick={() => navigate(`/player/${peer.accountId}`)}>
              <td className="peer-cell">
                <img src={peer.avatarUrl} alt="" className="peer-avatar" />
                <span>{peer.personaName}</span>
              </td>
              <td>{peer.gamesTogether}</td>
              <td>{peer.winrateTogether.toFixed(1)}%</td>
              <td style={{ color: peer.delta >= 0 ? 'var(--accent-green)' : 'var(--accent-red)' }}>
                {peer.delta >= 0 ? '+' : ''}{peer.delta.toFixed(1)}%
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default PeersTable;
