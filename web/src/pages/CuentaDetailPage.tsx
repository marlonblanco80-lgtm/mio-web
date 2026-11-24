import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  Banknote,
  CheckCircle2,
  Edit2,
  Plus,
  Trash2,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import {
  TipoColeccion,
  deleteCuenta,
  deleteMovimiento,
  subscribeCuentaById,
} from '../services/firestoreService';
import {
  CuentaItem,
  TIPO_INTERES_MONTO,
  calcularCuotaValor,
  calcularResumenCuenta,
} from '../types';
import { formatoFecha, formatoFechaHora, formatoMoneda } from '../utils/formatos';
import { ChipVencimiento } from '../components/ChipVencimiento';

interface Props {
  tipo: TipoColeccion;
}

export const CuentaDetailPage: React.FC<Props> = ({ tipo }) => {
  const { id } = useParams<{ id: string }>();
  const { user } = useAuth();
  const navigate = useNavigate();

  const esDeuda = tipo === 'debts';
  const rutaBase = esDeuda ? '/deudas' : '/prestamos';

  const [cuenta, setCuenta] = useState<CuentaItem | null>(null);
  const [cargando, setCargando] = useState(true);
  const [confirmDelete, setConfirmDelete] = useState(false);

  useEffect(() => {
    if (!user || !id) return;
    setCargando(true);
    const unsub = subscribeCuentaById(user.uid, tipo, id, (item) => {
      setCuenta(item);
      setCargando(false);
    });
    return unsub;
  }, [user, tipo, id]);

  const handleEliminarCuenta = async () => {
    if (!user || !cuenta) return;
    await deleteCuenta(user.uid, tipo, cuenta.id);
    navigate(-1);
  };

  if (cargando) {
    return (
      <div className="app-shell">
        <header className="top-bar">
          <div className="top-bar-left">
            <button className="icon-btn" onClick={() => navigate(-1)}>
              <ArrowLeft size={22} />
            </button>
            <span className="top-bar-title">Detalle</span>
          </div>
        </header>
        <div className="empty-state">Cargando...</div>
      </div>
    );
  }

  if (!cuenta) {
    return (
      <div className="app-shell">
        <header className="top-bar">
          <div className="top-bar-left">
            <button className="icon-btn" onClick={() => navigate(-1)}>
              <ArrowLeft size={22} />
            </button>
            <span className="top-bar-title">No encontrado</span>
          </div>
        </header>
        <div className="empty-state">
          <p>Este registro no existe o fue eliminado.</p>
        </div>
      </div>
    );
  }

  const resumen = calcularResumenCuenta(cuenta);
  const cuotaVal = calcularCuotaValor(resumen.total, cuenta.cantidadCuotas);

  return (
    <div className="app-shell">
      <header className="top-bar">
        <div className="top-bar-left">
          <button className="icon-btn" aria-label="Volver" onClick={() => navigate(-1)}>
            <ArrowLeft size={22} />
          </button>
          <span className="top-bar-title">{cuenta.nombre}</span>
        </div>
        <div className="top-bar-actions">
          <button
            className="icon-btn"
            aria-label="Editar"
            onClick={() => navigate(`${rutaBase}/${cuenta.id}/editar`)}
          >
            <Edit2 size={20} />
          </button>
          <button
            className="icon-btn danger"
            aria-label="Eliminar"
            onClick={() => setConfirmDelete(true)}
          >
            <Trash2 size={20} />
          </button>
        </div>
      </header>

      <main className="page-content with-fab">
        <section className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 10 }}>
            <h3 style={{ fontSize: '1rem', fontWeight: 700 }}>Montos</h3>
            <ChipVencimiento fechaLimite={cuenta.fechaLimite} saldo={resumen.saldoPendiente} />
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
            {cuenta.montos.map((m, idx) => (
              <div key={m.id} style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.94rem' }}>
                <span>{m.descripcion || `Monto ${idx + 1}`}</span>
                <span style={{ fontWeight: 600 }}>{formatoMoneda(m.montoBase)}</span>
              </div>
            ))}
          </div>

          <div className="divider" />

          <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.88rem', color: 'var(--texto-secundario)' }}>
            <span>Subtotal montos</span>
            <span>{formatoMoneda(resumen.sumaMontos)}</span>
          </div>

          <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.88rem', color: 'var(--texto-secundario)', marginTop: 4 }}>
            <span>
              {cuenta.tipoInteres === TIPO_INTERES_MONTO
                ? 'Interés fijo'
                : `Interés (${cuenta.interesPorcentaje}%)`}
            </span>
            <span>{formatoMoneda(resumen.total - resumen.sumaMontos)}</span>
          </div>

          {cuenta.cantidadCuotas && cuenta.cantidadCuotas > 0 && (
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.88rem', color: 'var(--texto-secundario)', marginTop: 4 }}>
              <span>Cuotas</span>
              <span>
                {cuenta.cantidadCuotas} × {formatoMoneda(cuotaVal)}
              </span>
            </div>
          )}

          {cuenta.fechaLimite && (
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.88rem', color: 'var(--texto-secundario)', marginTop: 4 }}>
              <span>Fecha límite</span>
              <span>{formatoFecha(cuenta.fechaLimite)}</span>
            </div>
          )}
        </section>

        <section className={`card card-summary ${esDeuda ? '' : 'loan-summary'}`}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <div>
              <div style={{ fontSize: '0.82rem', fontWeight: 600 }}>
                {esDeuda ? 'Saldo pendiente' : 'Por cobrar'}
              </div>
              <div style={{ fontSize: '1.5rem', fontWeight: 700 }}>
                {formatoMoneda(resumen.saldoPendiente)}
              </div>
            </div>
            <div style={{ textAlign: 'right' }}>
              <div style={{ fontSize: '0.82rem' }}>Total</div>
              <div style={{ fontSize: '1.1rem', fontWeight: 700 }}>{formatoMoneda(resumen.total)}</div>
            </div>
          </div>

          <div className={`progress-track ${esDeuda ? '' : 'loan-track'}`} style={{ margin: '12px 0 8px' }}>
            <div className="progress-fill" style={{ width: `${resumen.progreso * 100}%` }} />
          </div>

          <div style={{ fontSize: '0.82rem' }}>
            {esDeuda ? 'Abonado: ' : 'Cobrado: '}
            <strong>{formatoMoneda(resumen.totalPagado)}</strong> ({Math.round(resumen.progreso * 100)}%)
          </div>
        </section>

        {cuenta.fechaFinalizacion != null && (
          <section
            className="card"
            style={{
              backgroundColor: 'var(--verde-fondo)',
              color: 'var(--verde-oscuro)',
              display: 'flex',
              alignItems: 'center',
              gap: 12,
            }}
          >
            <CheckCircle2 size={28} />
            <div>
              <div style={{ fontWeight: 700 }}>
                {esDeuda ? '¡Deuda pagada!' : '¡Préstamo cobrado!'}
              </div>
              <div style={{ fontSize: '0.82rem' }}>
                {esDeuda ? 'Finalizaste esta deuda el ' : 'Completaste este cobro el '}
                {formatoFechaHora(cuenta.fechaFinalizacion)}
              </div>
            </div>
          </section>
        )}

        <h3 style={{ fontSize: '1rem', fontWeight: 700, marginTop: 4 }}>
          {esDeuda ? 'Historial de abonos' : 'Historial de cobros'}
        </h3>

        {cuenta.movimientos.length === 0 ? (
          <div className="card" style={{ textAlign: 'center', padding: 28, color: 'var(--texto-secundario)' }}>
            <Banknote size={36} style={{ marginBottom: 8 }} />
            <p style={{ fontSize: '0.92rem' }}>
              {esDeuda
                ? 'Todavía no hiciste ningún abono'
                : 'Todavía no registraste ningún cobro'}
            </p>
            {cuenta.fechaFinalizacion == null && (
              <button
                className="btn btn-primary"
                style={{ marginTop: 12 }}
                onClick={() => navigate(`${rutaBase}/${cuenta.id}/movimiento`)}
              >
                {esDeuda ? 'Registrar primer abono' : 'Registrar primer cobro'}
              </button>
            )}
          </div>
        ) : (
          cuenta.movimientos.map((mov) => (
            <div
              key={mov.id}
              className="card"
              style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10 }}
            >
              <div>
                <div style={{ fontWeight: 700, color: 'var(--verde-oscuro)' }}>
                  {formatoMoneda(mov.monto)}
                </div>
                <div style={{ fontSize: '0.82rem', color: 'var(--texto-secundario)' }}>
                  {formatoFecha(mov.fecha)}
                  {mov.nota ? ` · ${mov.nota}` : ''}
                </div>
              </div>
              <button
                className="icon-btn danger"
                aria-label="Eliminar movimiento"
                onClick={() => user && deleteMovimiento(user.uid, tipo, cuenta.id, mov.id)}
              >
                <Trash2 size={18} />
              </button>
            </div>
          ))
        )}
      </main>

      {cuenta.fechaFinalizacion == null && (
        <button
          className="fab"
          style={esDeuda ? undefined : { background: 'var(--azul-oscuro)' }}
          aria-label={esDeuda ? 'Nuevo abono' : 'Nuevo cobro'}
          onClick={() => navigate(`${rutaBase}/${cuenta.id}/movimiento`)}
        >
          <Plus size={26} />
        </button>
      )}

      {confirmDelete && (
        <div className="modal-backdrop" onClick={() => setConfirmDelete(false)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <h3>{esDeuda ? '¿Eliminar esta deuda?' : '¿Eliminar este préstamo?'}</h3>
            <p style={{ fontSize: '0.9rem', color: 'var(--texto-secundario)', lineHeight: 1.45 }}>
              Se borrará el registro con {cuenta.nombre}, todos sus montos y movimientos. Esta acción no se puede deshacer.
            </p>
            <div className="modal-actions">
              <button className="btn btn-outline" onClick={() => setConfirmDelete(false)}>
                Cancelar
              </button>
              <button className="btn btn-danger-text" onClick={handleEliminarCuenta}>
                Eliminar
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
