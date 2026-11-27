import type { ReactNode } from 'react';
import { render, screen } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';

const estado = vi.hoisted(() => ({
  user: null as { uid: string } | null,
  profile: null as any,
  loading: false,
  authError: null as string | null,
  signInWithGoogle: vi.fn(),
  logout: vi.fn(),
  updateProfile: vi.fn(),
}));

vi.mock('./context/AuthContext', () => ({
  AuthProvider: ({ children }: { children: ReactNode }) => children,
  useAuth: () => estado,
}));

vi.mock('./pages/LoginSplashPage', () => ({
  LoginSplashPage: () => <div>Pantalla de acceso</div>,
}));
vi.mock('./pages/HomePage', () => ({ HomePage: () => <div>Inicio</div> }));
vi.mock('./pages/CuentaListPage', () => ({
  CuentaListPage: ({ tipo }: { tipo: string }) => <div>Lista {tipo}</div>,
}));
vi.mock('./pages/HistorialPage', () => ({
  HistorialPage: ({ tipo }: { tipo: string }) => <div>Historial {tipo}</div>,
}));
vi.mock('./pages/CuentaFormPage', () => ({
  CuentaFormPage: ({ tipo }: { tipo: string }) => <div>Formulario {tipo}</div>,
}));
vi.mock('./pages/CuentaDetailPage', () => ({
  CuentaDetailPage: ({ tipo }: { tipo: string }) => <div>Detalle {tipo}</div>,
}));
vi.mock('./pages/MovimientoFormPage', () => ({
  MovimientoFormPage: ({ tipo }: { tipo: string }) => <div>Movimiento {tipo}</div>,
}));

import App from './App';

const conSesion = () => {
  estado.user = { uid: 'usuario-1' };
  estado.profile = { nombre: 'Ana' };
};

describe('navegación de la app web', () => {
  beforeEach(() => {
    estado.user = null;
    estado.profile = null;
    estado.loading = false;
    window.history.pushState({}, '', '/');
  });

  it('muestra la pantalla de acceso cuando no hay sesión', () => {
    render(<App />);
    expect(screen.getByText('Pantalla de acceso')).toBeInTheDocument();
  });

  it('muestra el estado de carga mientras se comprueba la sesión', () => {
    estado.loading = true;
    render(<App />);
    expect(screen.getByText(/Cargando Mi Cuentas/)).toBeInTheDocument();
  });

  it('entra al inicio cuando hay sesión', () => {
    conSesion();
    render(<App />);
    expect(screen.getByText('Inicio')).toBeInTheDocument();
  });

  it.each([
    ['/deudas', 'Lista debts'],
    ['/deudas/nuevo', 'Formulario debts'],
    ['/deudas/15', 'Detalle debts'],
    ['/deudas/15/editar', 'Formulario debts'],
    ['/deudas/15/movimiento', 'Movimiento debts'],
    ['/historial-deudas', 'Historial debts'],
    ['/prestamos', 'Lista loans'],
    ['/prestamos/nuevo', 'Formulario loans'],
    ['/prestamos/8', 'Detalle loans'],
    ['/prestamos/8/editar', 'Formulario loans'],
    ['/prestamos/8/movimiento', 'Movimiento loans'],
    ['/historial-prestamos', 'Historial loans'],
  ])('abre la ruta %s', (ruta, texto) => {
    conSesion();
    window.history.pushState({}, '', ruta);
    render(<App />);
    expect(screen.getByText(texto)).toBeInTheDocument();
  });

  it('devuelve al inicio si la ruta no existe', () => {
    conSesion();
    window.history.pushState({}, '', '/ruta-inexistente');
    render(<App />);
    expect(screen.getByText('Inicio')).toBeInTheDocument();
  });
});
