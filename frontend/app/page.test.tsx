import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import LoginPage from './page';

afterEach(() => {
  cleanup();
  window.localStorage.clear();
  vi.restoreAllMocks();
});

describe('LoginPage', () => {
  it('renders the seeded development credentials', () => {
    render(<LoginPage />);

    expect(screen.getByRole('heading', { name: 'Sign in to your workspace.' })).toBeInTheDocument();
    expect(screen.getByLabelText('Username')).toHaveValue('Seller1');
    expect(screen.getByLabelText('Password')).toHaveValue('Colombia123');
  });

  it('shows an error when authentication is rejected', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(null, { status: 401 })));
    render(<LoginPage />);

    fireEvent.click(screen.getByRole('button', { name: 'Sign in' }));

    await waitFor(() => expect(screen.getByText('Invalid username or password.')).toBeInTheDocument());
    expect(screen.getByRole('button', { name: 'Sign in' })).toBeEnabled();
  });
});