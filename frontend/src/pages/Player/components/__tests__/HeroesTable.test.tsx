import { describe, it, expect } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import HeroesTable from '../HeroesTable';
import { mockHeroStats } from '../../../../test/fixtures';

describe('HeroesTable', () => {
  it('renders all hero rows', () => {
    render(<HeroesTable data={mockHeroStats} />);
    const rows = screen.getAllByRole('row');
    // 1 header row + 5 data rows
    expect(rows).toHaveLength(6);
  });

  it('default sort by games descending', () => {
    render(<HeroesTable data={mockHeroStats} />);
    const rows = screen.getAllByRole('row');
    // First data row should be the hero with most games (Anti-Mage = 50)
    expect(rows[1]).toHaveTextContent('Anti-Mage');
    // Last data row should be the hero with fewest games (Crystal Maiden = 20)
    expect(rows[5]).toHaveTextContent('Crystal Maiden');
  });

  it('clicking header changes sort', () => {
    render(<HeroesTable data={mockHeroStats} />);
    // Click on winrate header to sort by winrate
    const winrateHeader = screen.getByText('player.winrate', { exact: false });
    fireEvent.click(winrateHeader);

    const rows = screen.getAllByRole('row');
    // After sorting by winrate desc, Anti-Mage (60%) should be first
    expect(rows[1]).toHaveTextContent('Anti-Mage');
    // Bane (40%) should be last
    expect(rows[5]).toHaveTextContent('Bane');
  });

  it('winrate bar has correct color (green for >55%)', () => {
    const { container } = render(<HeroesTable data={mockHeroStats} />);
    const winrateBars = container.querySelectorAll('.winrate-bar');
    // Anti-Mage has 60% winrate, which is > 55, so green
    // The first bar in sorted order (by games desc) is Anti-Mage
    expect(winrateBars[0]).toHaveStyle({ background: 'var(--accent-green)' });
  });
});
