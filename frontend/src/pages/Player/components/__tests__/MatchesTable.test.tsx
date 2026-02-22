import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import MatchesTable from '../MatchesTable';
import { mockMatchSummaries } from '../../../../test/fixtures';

function renderWithRouter(ui: React.ReactElement) {
  return render(<MemoryRouter>{ui}</MemoryRouter>);
}

describe('MatchesTable', () => {
  it('renders correct number of rows', () => {
    renderWithRouter(
      <MatchesTable data={mockMatchSummaries} isLoading={false} accountId={123} />
    );
    const rows = screen.getAllByRole('row');
    // 1 header + 3 data rows
    expect(rows).toHaveLength(4);
  });

  it('WIN shown in green, LOSS in red', () => {
    renderWithRouter(
      <MatchesTable data={mockMatchSummaries} isLoading={false} accountId={123} />
    );
    const wins = screen.getAllByText('WIN');
    const losses = screen.getAllByText('LOSS');

    wins.forEach((el) => {
      expect(el).toHaveClass('result-win');
    });
    losses.forEach((el) => {
      expect(el).toHaveClass('result-loss');
    });
  });

  it('duration formatted correctly', () => {
    renderWithRouter(
      <MatchesTable data={mockMatchSummaries} isLoading={false} accountId={123} />
    );
    // 2340 seconds = 39:00
    expect(screen.getByText('39:00')).toBeInTheDocument();
    // 1845 seconds = 30:45
    expect(screen.getByText('30:45')).toBeInTheDocument();
    // 3661 seconds = 61:01
    expect(screen.getByText('61:01')).toBeInTheDocument();
  });

  it('shows empty state when no data', () => {
    renderWithRouter(
      <MatchesTable data={[]} isLoading={false} accountId={123} />
    );
    expect(screen.getByText('common.noData')).toBeInTheDocument();
  });
});
