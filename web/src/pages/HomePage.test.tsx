import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, useLocation } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';

const estado = vi.hoisted(() => ({
  profile: null as any,
  updateProfile: vi.fn(),
  logout: vi.fn(),
}));

vi.mock('../context/AuthContext', () => ({
  useAuth: () => estado,
}));
vi.mock('../components/DrawerMenu', () => ({
  DrawerMenu: ({ open }: { open: boolean }) => (open ? <div>Menú de ajustes</div> : null),
}));

import { HomePage } from './HomePage';

function RutaActual() {
  const ubicacion = useLocation();
  return <span>Ruta actual: {ubicacion.pathname}</span>;
}

function renderizar() {
  return render(
    <MemoryRouter initialEntries={['/']}>
      <HomePage />
      <RutaActual />
    </MemoryRouter>
  );
}

describe('pantalla de inicio (web)', () => {
  beforeEach(() => {
    estado.profile = {
      nombre: 'Ana',
      email: 'ana@correo.com',
      telefono: '8888-1111',
      ciudad: 'San José',
      fechaNacimiento: Date.UTC(1995, 4, 10),
      fotoUrl: '',
      notificaciones: true,
    };
  });

  it('muestra los datos del perfil', () => {
    renderizar();
    expect(screen.getByText('Ana')).toBeInTheDocument();
    expect(screen.getAllByText('ana@correo.com')).toHaveLength(2);
    expect(screen.getByText(/8888-1111/)).toBeInTheDocument();
    expect(screen.getByText(/San José/)).toBeInTheDocument();
  });

  it.each([
    ['Mis deudas', '/deudas'],
    ['Mis préstamos', '/prestamos'],
    ['Historial de deudas', '/historial-deudas'],
    ['Historial de ganancias', '/historial-prestamos'],
  ])('navega desde la tarjeta "%s"', async (nombre, ruta) => {
    const usuario = userEvent.setup();
    renderizar();
    await usuario.click(screen.getByRole('button', { name: nombre }));
    expect(screen.getByText(`Ruta actual: ${ruta}`)).toBeInTheDocument();
  });

  it('abre el menú de ajustes', async () => {
    const usuario = userEvent.setup();
    renderizar();
    expect(screen.queryByText('Menú de ajustes')).not.toBeInTheDocument();
    await usuario.click(screen.getByRole('button', { name: 'Ajustes' }));
    expect(screen.getByText('Menú de ajustes')).toBeInTheDocument();
  });
});
