import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';

const estado = vi.hoisted(() => ({
  signInWithGoogle: vi.fn(),
  authError: null as string | null,
}));

vi.mock('../context/AuthContext', () => ({
  useAuth: () => estado,
}));

import { LoginSplashPage } from './LoginSplashPage';

describe('pantalla de acceso (web)', () => {
  beforeEach(() => {
    estado.signInWithGoogle.mockClear();
    estado.authError = null;
  });

  it('muestra el saludo y el botón de Google', () => {
    render(<LoginSplashPage />);
    expect(screen.getByRole('heading', { name: 'Mi Cuentas' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Continuar con Google/ })).toBeInTheDocument();
  });

  it('inicia sesión al tocar el botón', async () => {
    const usuario = userEvent.setup();
    render(<LoginSplashPage />);
    await usuario.click(screen.getByRole('button', { name: /Continuar con Google/ }));
    expect(estado.signInWithGoogle).toHaveBeenCalledTimes(1);
  });

  it('muestra el error de acceso', () => {
    estado.authError = 'No se pudo iniciar sesión';
    render(<LoginSplashPage />);
    expect(screen.getByText('No se pudo iniciar sesión')).toBeInTheDocument();
  });
});
