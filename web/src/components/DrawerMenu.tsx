import React, { useState } from 'react';
import { Bell, Edit2, Info, LogOut, User } from 'lucide-react';
import { UserProfile } from '../types';
import { inputDateAMillis, millisAInputDate } from '../utils/formatos';

interface Props {
  open: boolean;
  onClose: () => void;
  profile: UserProfile;
  onSaveProfile: (p: UserProfile) => Promise<void>;
  onLogout: () => Promise<void>;
}

export const DrawerMenu: React.FC<Props> = ({
  open,
  onClose,
  profile,
  onSaveProfile,
  onLogout,
}) => {
  const [showEdit, setShowEdit] = useState(false);
  const [showAbout, setShowAbout] = useState(false);

  const [nombre, setNombre] = useState(profile.nombre);
  const [email, setEmail] = useState(profile.email);
  const [telefono, setTelefono] = useState(profile.telefono);
  const [ciudad, setCiudad] = useState(profile.ciudad);
  const [fechaNacStr, setFechaNacStr] = useState(millisAInputDate(profile.fechaNacimiento));
  const [saving, setSaving] = useState(false);

  const abrirEdicion = () => {
    setNombre(profile.nombre);
    setEmail(profile.email);
    setTelefono(profile.telefono);
    setCiudad(profile.ciudad);
    setFechaNacStr(millisAInputDate(profile.fechaNacimiento));
    onClose();
    setShowEdit(true);
  };

  const guardarPerfil = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      await onSaveProfile({
        ...profile,
        nombre: nombre.trim(),
        email: email.trim(),
        telefono: telefono.trim(),
        ciudad: ciudad.trim(),
        fechaNacimiento: inputDateAMillis(fechaNacStr),
      });
      setShowEdit(false);
    } finally {
      setSaving(false);
    }
  };

  const toggleNotificaciones = async () => {
    await onSaveProfile({
      ...profile,
      notificaciones: !profile.notificaciones,
    });
  };

  return (
    <>
      {open && (
        <div className="drawer-backdrop" onClick={onClose}>
          <div className="drawer-sheet" onClick={(e) => e.stopPropagation()}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 12, padding: '8px 10px' }}>
              <div className="avatar" style={{ width: 52, height: 52 }}>
                {profile.fotoUrl ? (
                  <img src={profile.fotoUrl} alt="Foto de perfil" referrerPolicy="no-referrer" />
                ) : (
                  <User size={26} />
                )}
              </div>
              <div style={{ minWidth: 0 }}>
                <div style={{ fontWeight: 700, fontSize: '1rem', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                  {profile.nombre || 'Mi perfil'}
                </div>
                <div style={{ fontSize: '0.8rem', color: 'var(--texto-secundario)', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                  {profile.email || 'Sin correo'}
                </div>
              </div>
            </div>

            <div className="divider" />

            <button className="drawer-item" onClick={abrirEdicion}>
              <Edit2 size={18} />
              Editar perfil
            </button>

            <div className="drawer-item" style={{ justifyContent: 'space-between', cursor: 'default' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 14 }}>
                <Bell size={18} color="var(--texto-secundario)" />
                <div>
                  <div style={{ fontWeight: 500 }}>Recordatorios</div>
                  <div style={{ fontSize: '0.75rem', color: 'var(--texto-secundario)' }}>
                    Avisos de deudas vencidas y por vencer
                  </div>
                </div>
              </div>
              <input
                type="checkbox"
                checked={profile.notificaciones}
                onChange={toggleNotificaciones}
                style={{ width: 18, height: 18, accentColor: 'var(--verde)', cursor: 'pointer' }}
              />
            </div>

            <div className="divider" />

            <button
              className="drawer-item"
              onClick={() => {
                onClose();
                setShowAbout(true);
              }}
            >
              <Info size={18} />
              Acerca de
            </button>

            <button
              className="drawer-item"
              style={{ color: 'var(--rojo-deuda)', marginTop: 'auto' }}
              onClick={() => {
                onClose();
                onLogout();
              }}
            >
              <LogOut size={18} />
              Cerrar sesión
            </button>
          </div>
        </div>
      )}

      {showEdit && (
        <div className="modal-backdrop" onClick={() => setShowEdit(false)}>
          <form className="modal-card" onSubmit={guardarPerfil} onClick={(e) => e.stopPropagation()}>
            <h3 style={{ fontSize: '1.15rem' }}>Editar perfil</h3>
            <div className="field-group">
              <label className="field-label">Nombre</label>
              <div className="input-wrap">
                <input value={nombre} onChange={(e) => setNombre(e.target.value)} placeholder="Tu nombre" />
              </div>
            </div>
            <div className="field-group">
              <label className="field-label">Correo</label>
              <div className="input-wrap">
                <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="correo@ejemplo.com" />
              </div>
            </div>
            <div className="field-group">
              <label className="field-label">Teléfono</label>
              <div className="input-wrap">
                <input type="tel" value={telefono} onChange={(e) => setTelefono(e.target.value)} placeholder="8888-8888" />
              </div>
            </div>
            <div className="field-group">
              <label className="field-label">Ciudad</label>
              <div className="input-wrap">
                <input value={ciudad} onChange={(e) => setCiudad(e.target.value)} placeholder="San José" />
              </div>
            </div>
            <div className="field-group">
              <label className="field-label">Fecha de nacimiento</label>
              <div className="input-wrap">
                <input type="date" value={fechaNacStr} onChange={(e) => setFechaNacStr(e.target.value)} />
              </div>
            </div>
            <div className="modal-actions">
              <button type="button" className="btn btn-outline" onClick={() => setShowEdit(false)}>
                Cancelar
              </button>
              <button type="submit" className="btn btn-primary" disabled={saving}>
                {saving ? 'Guardando...' : 'Guardar'}
              </button>
            </div>
          </form>
        </div>
      )}

      {showAbout && (
        <div className="modal-backdrop" onClick={() => setShowAbout(false)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <h3 style={{ fontSize: '1.15rem' }}>Acerca de Mi Cuentas</h3>
            <p style={{ fontSize: '0.92rem' }}>Versión Web 1.0.0</p>
            <p style={{ fontSize: '0.9rem', color: 'var(--texto-secundario)', lineHeight: 1.5 }}>
              App para llevar el control de tus deudas y préstamos: montos, intereses,
              cuotas, abonos, cobros y respaldo en tu cuenta de Google.
            </p>
            <div className="modal-actions">
              <button className="btn btn-text" onClick={() => setShowAbout(false)}>
                Cerrar
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
};
