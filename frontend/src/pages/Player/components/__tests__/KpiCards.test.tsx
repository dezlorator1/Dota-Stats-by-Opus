import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import KpiCards from '../KpiCards';
import { mockKpiData, mockKpiDataLowWinrate, mockKpiDataNeutralForm } from '../../../../test/fixtures';

describe('KpiCards', () => {
  it('renders 4 KPI cards', () => {
    const { container } = render(<KpiCards data={mockKpiData} />);
    const cards = container.querySelectorAll('.kpi-card');
    expect(cards).toHaveLength(4);
  });

  it('shows correct winrate percentage', () => {
    render(<KpiCards data={mockKpiData} />);
    expect(screen.getByText('55.3%')).toBeInTheDocument();
  });

  it('winrate card green when > 50%', () => {
    render(<KpiCards data={mockKpiData} />);
    const winrateValue = screen.getByText('55.3%');
    expect(winrateValue).toHaveStyle({ color: 'var(--accent-green)' });
  });

  it('winrate card red when < 50%', () => {
    render(<KpiCards data={mockKpiDataLowWinrate} />);
    const winrateValue = screen.getByText('42.1%');
    expect(winrateValue).toHaveStyle({ color: 'var(--accent-red)' });
  });

  it('form arrow up when >= 7 wins', () => {
    render(<KpiCards data={mockKpiData} />);
    const formArrow = screen.getByText('\u2191');
    expect(formArrow).toBeInTheDocument();
    expect(formArrow).toHaveStyle({ color: 'var(--accent-green)' });
  });

  it('form arrow down when <= 3 wins', () => {
    render(<KpiCards data={mockKpiDataLowWinrate} />);
    const formArrow = screen.getByText('\u2193');
    expect(formArrow).toBeInTheDocument();
    expect(formArrow).toHaveStyle({ color: 'var(--accent-red)' });
  });
});
