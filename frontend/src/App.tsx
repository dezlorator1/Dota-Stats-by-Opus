import { Routes, Route } from 'react-router-dom';
import Layout from './components/Layout/Layout';
import Home from './pages/Home/Home';
import PlayerLayout from './pages/Player/PlayerLayout';
import Dashboard from './pages/Player/Dashboard';
import Matches from './pages/Player/Matches';
import Heroes from './pages/Player/Heroes';
import MatchDetail from './pages/Match/MatchDetail';

function App() {
  return (
    <Routes>
      <Route path="/" element={<Layout />}>
        <Route index element={<Home />} />
        <Route path="player/:accountId" element={<PlayerLayout />}>
          <Route index element={<Dashboard />} />
          <Route path="matches" element={<Matches />} />
          <Route path="heroes" element={<Heroes />} />
        </Route>
        <Route path="match/:matchId" element={<MatchDetail />} />
      </Route>
    </Routes>
  );
}

export default App;
