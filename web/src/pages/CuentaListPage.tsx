import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ArrowLeft, Plus, Receipt, Wallet } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { TipoColeccion, subscribeCuentas } from '../services/firestoreService';
import { CuentaItem, calcularResumenCuenta } from '../types';
import { formatoMoneda } from '../utils/formatos';
import { ChipVencimiento } from '../components/ChipVencimiento';

interface Props {
  tipo: TipoColeccion;
}

export const CuentaListPage: React.FC<Props> = ({ tipo }) => {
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
      setItems(data.filter((c) => c.fechaFinalizacion == null));
      setCargando(false);
    });
    return unsub;
  }, [user, tipo]);

  const resumenGeneral = items.reduce(
    (acc, item) => {
      const r = calcularResumenCuenta(item);
      acc.total += r.total;
      acc.pagado += r.totalPagado;
      acc.pendiente += r.saldoPendiente;
      return acc;
    },
    { total: 0, pagado: 0, pendiente: 0 }
  );

  return (
    <div className="app-shell">
      <header className="top-bar">
        <div className="top-bar-left">
          <button className="icon-btn" aria-label="Volver" onClick={() => navigate('/')}>
            <ArrowLeft size={22} />
          </button>
          <span className="top-bar-title">{esDeuda ? 'Mis deudas' : 'Mis préstamos'}</span>
        </div>
      </header>

      {cargando ? (
        <div className="empty-state">Cargando...</div>
      ) : items.length === 0 ? (
        <div className="empty-state">
          {esDeuda ? <Wallet size={64} /> : <Receipt size={64} />}
          <h3>
            {esDeuda ? 'No tenés deudas registradas' : 'No tenés préstamos registrados'}
          </h3>
          <p style={{ maxWidth: 280, fontSize: '0.9rem' }}>
            {esDeuda
              ? 'Tocá el botón + para agregar tu primera deuda'
              : 'Tocá el botón + para agregar tu primer préstamo'}
          </p>
        </div>
      ) : (
        <main className="page-content with-fab">
          {items.map((item) => {
            const r = calcularResumenCuenta(item);
            const cantMontos = item.montos.length;
            const cantMovs = item.movimientos.length;
            return (
              <div
                key={item.id}
                className="card card-clickable"
                onClick={() => navigate(`${rutaBase}/${item.id}`)}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 10 }}>
                  <div style={{ minWidth: 0 }}>
                    <div style={{ fontWeight: 700, fontSize: '1.05rem' }}>{item.nombre}</div>
                    <div style={{ fontSize: '0.85rem', color: 'var(--texto-secundario)', marginTop: 2 }}>
                      {cantMontos === 1 ? '1 monto' : `${cantMontos} montos`}
                    </div>
                  </div>
                  <div style={{ textAlign: 'right', flexShrink: 0 }}>
                    <div
                      style={{
                        fontWeight: 700,
                        fontSize: '1.05rem',
                        color: r.saldoPendiente > 0 ? 'var(--rojo-deuda)' : 'var(--verde-oscuro)',
                      }}
                    >
                      {formatoMoneda(r.saldoPendiente)}
                    </div>
                    <div style={{ fontSize: '0.78rem', color: 'var(--texto-secundario)' }}>
                      de {formatoMoneda(r.total)}
                    </div>
                  </div>
                </div>

                <div className={`progress-track ${esDeuda ? '' : 'loan-track'}`} style={{ margin: '12px 0' }}>
                  <div className="progress-fill" style={{ width: `${r.progreso * 100}%` }} />
                </div>

                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <ChipVencimiento fechaLimite={item.fechaLimite} saldo={r.saldoPendiente} />
                  <span style={{ fontSize: '0.8rem', color: 'var(--texto-secundario)' }}>
                    {esDeuda
                      ? cantMovs === 1
                        ? '1 abono'
                        : `${cantMovs} abonos`
                      : cantMovs === 1
                        ? '1 cobro'
                        : `${cantMovs} cobros`}
                  </span>
                </div>
              </div>
            );
          })}

          <div className={`card card-summary ${esDeuda ? '' : 'loan-summary'}`}>
            <div style={{ fontSize: '0.82rem', fontWeight: 600 }}>
              {esDeuda ? 'Saldo pendiente' : 'Por cobrar'}
            </div>
            <div style={{ fontSize: '1.6rem', fontWeight: 700, marginTop: 2 }}>
              {formatoMoneda(resumenGeneral.pendiente)}
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: 14 }}>
              <div>
                <div style={{ fontSize: '0.78rem' }}>
                  {esDeuda ? 'Total deudas' : 'Total prestado'}
                </div>
                <div style={{ fontWeight: 700, fontSize: '1rem' }}>
                  {formatoMoneda(resumenGeneral.total)}
                </div>
              </div>
              <div style={{ textAlign: 'right' }}>
                <div style={{ fontSize: '0.78rem' }}>
                  {esDeuda ? 'Total abonado' : 'Total cobrado'}
                </div>
                <div style={{ fontWeight: 700, fontSize: '1rem' }}>
                  {formatoMoneda(resumenGeneral.pagado)}
                </div>
              </div>
            </div>
          </div>
        </main>
      )}

      <button
        className="fab"
        style={esDeuda ? undefined : { background: 'var(--azul-oscuro)' }}
        aria-label={esDeuda ? 'Nueva deuda' : 'Nuevo préstamo'}
        onClick={() => navigate(`${rutaBase}/nuevo`)}
      >
        <Plus size={26} />
      </button>
    </div>
  );
};
