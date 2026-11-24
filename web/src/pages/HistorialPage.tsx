import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ArrowLeft, CheckCircle2, History } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { TipoColeccion, subscribeCuentas } from '../services/firestoreService';
import { CuentaItem, calcularResumenCuenta } from '../types';
import { formatoFechaHora, formatoMoneda } from '../utils/formatos';

interface Props {
  tipo: TipoColeccion;
}

export const HistorialPage: React.FC<Props> = ({ tipo }) => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [items, setItems] = useState<CuentaItem[]>([]);
  const [cargando, setCargando] = useState(true);

  const esDeuda = tipo === 'debts';
  const rutaBase = esDeuda ? '/deudas' : '/prestamos';

  useEffect(() => {
    if (!user) return;
    setCargando(true);
    const unsub = subscribeCuentas(user.uid, tipo, (data) => {
      const finalizadas = data
        .filter((c) => c.fechaFinalizacion != null)
        .sort((a, b) => (b.fechaFinalizacion ?? 0) - (a.fechaFinalizacion ?? 0));
      setItems(finalizadas);
      setCargando(false);
    });
    return unsub;
  }, [user, tipo]);

  return (
    <div className="app-shell">
      <header className="top-bar">
        <div className="top-bar-left">
          <button className="icon-btn" aria-label="Volver" onClick={() => navigate('/')}>
            <ArrowLeft size={22} />
          </button>
          <span className="top-bar-title">
            {esDeuda ? 'Historial de deudas' : 'Historial de ganancias'}
          </span>
        </div>
      </header>

      {cargando ? (
        <div className="empty-state">Cargando...</div>
      ) : items.length === 0 ? (
        <div className="empty-state">
          <History size={64} />
          <h3>{esDeuda ? 'Aún no hay deudas pagadas' : 'Aún no hay préstamos cobrados'}</h3>
          <p style={{ maxWidth: 300, fontSize: '0.9rem', lineHeight: 1.45 }}>
            {esDeuda
              ? 'Cuando termines de pagar una deuda, va a quedar guardada acá con la fecha y hora en que la finalizaste.'
              : 'Cuando termines de cobrar un préstamo, va a quedar guardado acá con la fecha y hora en que lo completaste.'}
          </p>
        </div>
      ) : (
        <main className="page-content">
          {items.map((item) => {
            const { total } = calcularResumenCuenta(item);
            return (
              <div
                key={item.id}
                className="card card-clickable"
                onClick={() => navigate(`${rutaBase}/${item.id}`)}
                style={{ display: 'flex', alignItems: 'center', gap: 14 }}
              >
                <CheckCircle2 size={28} color="var(--verde-oscuro)" style={{ flexShrink: 0 }} />
                <div style={{ flex: 1, minWidth: 0 }}>
                  <div style={{ fontWeight: 700, fontSize: '1.02rem' }}>{item.nombre}</div>
                  <div style={{ fontSize: '0.82rem', color: 'var(--texto-secundario)', marginTop: 2 }}>
                    {esDeuda ? 'Pagada el ' : 'Cobrado el '}
                    {item.fechaFinalizacion ? formatoFechaHora(item.fechaFinalizacion) : ''}
                  </div>
                </div>
                <div style={{ fontWeight: 700, color: 'var(--verde-oscuro)', flexShrink: 0 }}>
                  {formatoMoneda(total)}
                </div>
              </div>
            );
          })}
        </main>
      )}
    </div>
  );
};
