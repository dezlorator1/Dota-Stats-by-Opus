import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import ErrorState from '../ErrorState/ErrorState';

describe('ErrorState', () => {
  it('renders error message', () => {
    render(<ErrorState message="Something went wrong" />);
    expect(screen.getByText('Something went wrong')).toBeInTheDocument();
  });

  it('retry button calls callback', () => {
    const onRetry = vi.fn();
    render(<ErrorState message="Error occurred" onRetry={onRetry} />);
    const retryButton = screen.getByText('common.retry');
    fireEvent.click(retryButton);
    expect(onRetry).toHaveBeenCalledTimes(1);
  });

  it('no retry button when no callback', () => {
    render(<ErrorState message="Error occurred" />);
    expect(screen.queryByText('common.retry')).not.toBeInTheDocument();
  });
});
