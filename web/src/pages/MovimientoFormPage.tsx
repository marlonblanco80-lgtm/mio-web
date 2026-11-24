import React, { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { TipoColeccion, addMovimiento } from '../services/firestoreService';
import {
  generarId,
  hoyMillis,
  inputDateAMillis,
  millisAInputDate,
  parsearMonto,
} from '../utils/formatos';

interface Props {
  tipo: TipoColeccion;
}

export const MovimientoFormPage: React.FC<Props> = ({ tipo }) => {
  const { id } = useParams<{ id: string }>();
  const { user } = useAuth();
  const navigate = useNavigate();

  const esDeuda = tipo === 'debts';

  const [monto, setMonto] = useState('');
  const [fechaStr, setFechaStr] = useState(millisAInputDate(hoyMillis()));
  const [nota, setNota] = useState('');
  const [errorMonto, setErrorMonto] = useState(false);
  const [guardando, setGuardando] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const montoValido = parsearMonto(monto);
    if (!user || !id || montoValido == null || montoValido <= 0) {
      setErrorMonto(true);
      return;
    }

    setGuardando(true);
    try {
      await addMovimiento(user.uid, tipo, id, {
        id: generarId(),
        monto: montoValido,
        fecha: inputDateAMillis(fechaStr) ?? hoyMillis(),
        nota: nota.trim(),
      });
      navigate(-1);
    } finally {
      setGuardando(false);
    }
  };

  return (
    <div className="app-shell">
      <header className="top-bar">
        <div className="top-bar-left">
          <button className="icon-btn" aria-label="Volver" onClick={() => navigate(-1)}>
            <ArrowLeft size={22} />
          </button>
          <span className="top-bar-title">{esDeuda ? 'Nuevo abono' : 'Nuevo cobro'}</span>
        </div>
      </header>

      <form className="page-content" onSubmit={handleSubmit}>
        <p style={{ fontSize: '0.92rem', color: 'var(--texto-secundario)' }}>
          {esDeuda ? 'Anotá el pago que hiciste' : 'Anotá el cobro que recibiste'}
        </p>

        <div className="field-group">
          <label className="field-label">
            {esDeuda ? 'Monto abonado' : 'Monto cobrado'}
          </label>
          <div className={`input-wrap ${errorMonto ? 'error' : ''}`}>
            <span className="input-prefix">₡</span>
            <input
              type="number"
              step="any"
              min="0"
              value={monto}
              onChange={(e) => {
                setMonto(e.target.value);
                setErrorMonto(false);
              }}
              placeholder="0.00"
              autoFocus
            />
          </div>
          {errorMonto && (
            <span className="field-error">Ingresá un monto válido mayor a cero</span>
          )}
        </div>

        <div className="field-group">
          <label className="field-label">
            {esDeuda ? 'Fecha del abono' : 'Fecha del cobro'}
          </label>
          <div className="input-wrap">
            <input
              type="date"
              value={fechaStr}
              onChange={(e) => setFechaStr(e.target.value)}
            />
          </div>
        </div>

        <div className="field-group">
          <label className="field-label">Nota (opcional)</label>
          <div className="input-wrap">
            <input
              value={nota}
              onChange={(e) => setNota(e.target.value)}
              maxLength={300}
              placeholder="Ej: Transferencia SINPE"
            />
          </div>
        </div>

        <div style={{ flex: 1 }} />

        <button type="submit" className="btn btn-primary btn-full" disabled={guardando}>
          {guardando
            ? 'Guardando...'
            : esDeuda
              ? 'Guardar abono'
              : 'Guardar cobro'}
        </button>
      </form>
    </div>
  );
};
