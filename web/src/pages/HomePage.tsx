import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Cake,
  History,
  Mail,
  MapPin,
  Menu,
  Phone,
  Receipt,
  User,
  Wallet,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { DrawerMenu } from '../components/DrawerMenu';
import { formatoFecha } from '../utils/formatos';

export const HomePage: React.FC = () => {
  const { profile, updateProfile, logout } = useAuth();
  const navigate = useNavigate();
  const [drawerOpen, setDrawerOpen] = useState(false);

  if (!profile) return null;

  return (
    <div className="app-shell">
      <header className="top-bar">
        <div className="top-bar-left">
          <span className="top-bar-title">Mi Cuentas</span>
        </div>
        <div className="top-bar-actions">
          <button
            className="icon-btn"
            aria-label="Ajustes"
            onClick={() => setDrawerOpen(true)}
          >
            <Menu size={22} />
          </button>
        </div>
      </header>

      <main className="page-content">
        <section className="card" style={{ padding: 20 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
            <div className="avatar" style={{ width: 80, height: 80 }}>
              {profile.fotoUrl ? (
                <img src={profile.fotoUrl} alt="Foto de perfil" referrerPolicy="no-referrer" />
              ) : (
                <User size={40} />
              )}
            </div>
            <div style={{ minWidth: 0 }}>
              <h2 style={{ fontSize: '1.3rem', fontWeight: 700, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                {profile.nombre || 'Mi perfil'}
              </h2>
              <p style={{ fontSize: '0.88rem', color: 'var(--texto-secundario)', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                {profile.email || 'Sin correo electrónico'}
              </p>
            </div>
          </div>

          <div className="divider" style={{ margin: '16px 0 10px' }} />

          <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
            <DatoPerfil icon={<Mail size={18} color="var(--verde)" />} label="Correo" value={profile.email || '—'} />
            <DatoPerfil icon={<Phone size={18} color="var(--verde)" />} label="Teléfono" value={profile.telefono || '—'} />
            <DatoPerfil icon={<MapPin size={18} color="var(--verde)" />} label="Ciudad" value={profile.ciudad || '—'} />
            <DatoPerfil
              icon={<Cake size={18} color="var(--verde)" />}
              label="Fecha de nacimiento"
              value={profile.fechaNacimiento ? formatoFecha(profile.fechaNacimiento) : '—'}
            />
          </div>
        </section>

        <section className="home-grid">
          <button
            className="menu-tile"
            aria-label="Mis deudas"
            style={{ backgroundColor: 'var(--verde-fondo)', color: 'var(--verde-oscuro)' }}
            onClick={() => navigate('/deudas')}
          >
            <Wallet size={40} />
            <span className="menu-tile-title">Mis<br />deudas</span>
            <span className="menu-tile-sub">Gestioná tus deudas</span>
          </button>

          <button
            className="menu-tile"
            aria-label="Mis préstamos"
            style={{ backgroundColor: 'var(--azul-fondo)', color: 'var(--azul-oscuro)' }}
            onClick={() => navigate('/prestamos')}
          >
            <Receipt size={40} />
            <span className="menu-tile-title">Mis<br />préstamos</span>
            <span className="menu-tile-sub">Te deben</span>
          </button>

          <button
            className="menu-tile"
            aria-label="Historial de deudas"
            style={{ backgroundColor: 'var(--ambar-fondo)', color: 'var(--ambar-oscuro)' }}
            onClick={() => navigate('/historial-deudas')}
          >
            <History size={40} />
            <span className="menu-tile-title">Historial<br />deudas</span>
            <span className="menu-tile-sub">Pagadas</span>
          </button>

          <button
            className="menu-tile"
            aria-label="Historial de ganancias"
            style={{ backgroundColor: 'var(--morado-fondo)', color: 'var(--morado-oscuro)' }}
            onClick={() => navigate('/historial-prestamos')}
          >
            <History size={40} />
            <span className="menu-tile-title">Historial<br />ganancias</span>
            <span className="menu-tile-sub">Cobrados</span>
          </button>
        </section>
      </main>

      <DrawerMenu
        open={drawerOpen}
        onClose={() => setDrawerOpen(false)}
        profile={profile}
        onSaveProfile={updateProfile}
        onLogout={logout}
      />
    </div>
  );
};

const DatoPerfil: React.FC<{ icon: React.ReactNode; label: string; value: string }> = ({
  icon,
  label,
  value,
}) => (
  <div style={{ display: 'flex', alignItems: 'center', gap: 10, fontSize: '0.9rem' }}>
    {icon}
    <span style={{ color: 'var(--texto-secundario)' }}>{label}:</span>
    <span style={{ fontWeight: 500, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
      {value}
    </span>
  </div>
);
