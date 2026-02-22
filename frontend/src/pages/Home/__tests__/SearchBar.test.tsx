import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import SearchBar from '../SearchBar';

// Mock the hooks used by SearchBar
vi.mock('../../../hooks/useApi', () => ({
  useSearchPlayers: () => ({ data: undefined, isLoading: false }),
}));

vi.mock('../../../hooks/useRecentlyViewed', () => ({
  useRecentlyViewed: () => ({
    recentlyViewed: [],
    addToRecentlyViewed: vi.fn(),
    removeFromRecentlyViewed: vi.fn(),
  }),
}));

function renderWithRouter(ui: React.ReactElement) {
  return render(<MemoryRouter>{ui}</MemoryRouter>);
}

describe('SearchBar', () => {
  it('renders input field', () => {
    renderWithRouter(<SearchBar />);
    const input = screen.getByRole('textbox');
    expect(input).toBeInTheDocument();
  });

  it('shows placeholder text', () => {
    renderWithRouter(<SearchBar />);
    const input = screen.getByPlaceholderText('home.searchPlaceholder');
    expect(input).toBeInTheDocument();
  });

  it('renders without crashing', () => {
    const { container } = renderWithRouter(<SearchBar />);
    expect(container.querySelector('.search-bar')).toBeInTheDocument();
  });
});
