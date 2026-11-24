import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, Trash2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import {
  TipoColeccion,
  saveCuenta,
  subscribeCuentaById,
} from '../services/firestoreService';
import {
  CuentaItem,
  MontoItem,
  TIPO_INTERES_MONTO,
  TIPO_INTERES_PORCENTAJE,
  TipoInteres,
  calcularCuotaValor,
  calcularTotalConInteres,
} from '../types';
import {
  formatoMoneda,
  generarId,
  inputDateAMillis,
  millisAInputDate,
  parsearMonto,
} from '../utils/formatos';

interface Props {
  tipo: TipoColeccion;
}

interface MontoFormRow {
  id: string;
  descripcion: string;
  base: string;
}

export const CuentaFormPage: React.FC<Props> = ({ tipo }) => {
  const { id } = useParams<{ id: string }>();
  const { user } = useAuth();
  const navigate = useNavigate();

  const esDeuda = tipo === 'debts';
  const esEdicion = Boolean(id);

  const [nombre, setNombre] = useState('');
  const [fechaLimiteStr, setFechaLimiteStr] = useState('');
  const [tipoInteres, setTipoInteres] = useState<TipoInteres>(TIPO_INTERES_PORCENTAJE);
  const [interes, setInteres] = useState('');
  const [cuotas, setCuotas] = useState('');
  const [montos, setMontos] = useState<MontoFormRow[]>([
    { id: generarId(), descripcion: '', base: '' },
  ]);
  const [cuentaOriginal, setCuentaOriginal] = useState<CuentaItem | null>(null);
  const [mostrarErrores, setMostrarErrores] = useState(false);
  const [guardando, setGuardando] = useState(false);

  useEffect(() => {
    if (!user || !id) return;
    const unsub = subscribeCuentaById(user.uid, tipo, id, (item) => {
      if (!item) return;
      setCuentaOriginal(item);
      setNombre(item.nombre);
      setFechaLimiteStr(millisAInputDate(item.fechaLimite));
      setTipoInteres(item.tipoInteres);
      const valInteres =
        item.tipoInteres === TIPO_INTERES_MONTO
          ? item.interesMonto
          : item.interesPorcentaje;
      setInteres(valInteres === 0 ? '' : String(valInteres));
      setCuotas(item.cantidadCuotas ? String(item.cantidadCuotas) : '');
      setMontos(
        item.montos.length > 0
          ? item.montos.map((m) => ({
              id: m.id,
              descripcion: m.descripcion,
              base: String(m.montoBase),
            }))
          : [{ id: generarId(), descripcion: '', base: '' }]
      );
    });
    return unsub;
  }, [user, tipo, id]);

  const sumaMontos = montos.reduce((acc, m) => acc + (parsearMonto(m.base) ?? 0), 0);
  const interesValor = parsearMonto(interes) ?? 0;
  const esMontoFijo = tipoInteres === TIPO_INTERES_MONTO;
  const totalCalculado = calcularTotalConInteres(
    {
      tipoInteres,
      interesPorcentaje: esMontoFijo ? 0 : interesValor,
      interesMonto: esMontoFijo ? interesValor : 0,
    },
    sumaMontos
  );
  const cuotaNumero = parseInt(cuotas.trim(), 10) || 0;
  const cuotaValor = calcularCuotaValor(totalCalculado, cuotaNumero > 0 ? cuotaNumero : null);

  const errorNombre = mostrarErrores && !nombre.trim();
  const interesInvalido = mostrarErrores && interesValor < 0;
  const cuotasInvalido =
    mostrarErrores && cuotas.trim().length > 0 && cuotaNumero <= 0;

  const handleGuardar = async (e: React.FormEvent) => {
    e.preventDefault();
    setMostrarErrores(true);
    const montosValidos =
      montos.length > 0 && montos.every((m) => (parsearMonto(m.base) ?? 0) > 0);
    if (
      !user ||
      !nombre.trim() ||
      !montosValidos ||
      interesValor < 0 ||
      (cuotas.trim().length > 0 && cuotaNumero <= 0)
    ) {
      return;
    }

    setGuardando(true);
    try {
      const montosLimpios: MontoItem[] = montos.map((m) => ({
        id: m.id,
        descripcion: m.descripcion.trim(),
        montoBase: parsearMonto(m.base)!,
      }));

      await saveCuenta(
        user.uid,
        tipo,
        {
          nombre: nombre.trim(),
          fechaLimite: inputDateAMillis(fechaLimiteStr),
          tipoInteres,
          interesPorcentaje: esMontoFijo ? 0 : interesValor,
          interesMonto: esMontoFijo ? interesValor : 0,
          cantidadCuotas: cuotaNumero > 0 ? cuotaNumero : null,
          fechaFinalizacion: cuentaOriginal?.fechaFinalizacion ?? null,
          fechaCreacion: cuentaOriginal?.fechaCreacion ?? Date.now(),
          montos: montosLimpios,
          movimientos: cuentaOriginal?.movimientos ?? [],
        },
        id
      );
      navigate(-1);
    } finally {
      setGuardando(false);
    }
  };

  const titulo = esEdicion
    ? esDeuda
      ? 'Editar deuda'
      : 'Editar préstamo'
    : esDeuda
      ? 'Nueva deuda'
      : 'Nuevo préstamo';

  return (
    <div className="app-shell">
      <header className="top-bar">
        <div className="top-bar-left">
          <button className="icon-btn" aria-label="Volver" onClick={() => navigate(-1)}>
            <ArrowLeft size={22} />
          </button>
          <span className="top-bar-title">{titulo}</span>
        </div>
      </header>

      <form className="page-content" onSubmit={handleGuardar}>
        <div className="field-group">
          <label className="field-label">
            {esDeuda ? '¿A quién le debés?' : '¿A quién le prestaste?'}
          </label>
          <div className={`input-wrap ${errorNombre ? 'error' : ''}`}>
            <input
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
              maxLength={150}
              placeholder="Nombre de la persona o entidad"
            />
          </div>
          {errorNombre && <span className="field-error">Escribí el nombre de la persona</span>}
        </div>

        <div>
          <h3 style={{ fontSize: '1rem', fontWeight: 700 }}>Montos</h3>
          <p style={{ fontSize: '0.82rem', color: 'var(--texto-secundario)', marginTop: 2 }}>
            {esDeuda
              ? 'Cargá cada cosa que debés por separado. Se suman todas para armar el total de la deuda.'
              : 'Cargá cada monto que prestaste. Se suman todos para armar el total del préstamo.'}
          </p>
        </div>

        {montos.map((m, idx) => {
          const baseInvalida = mostrarErrores && (parsearMonto(m.base) ?? 0) <= 0;
          return (
            <div key={m.id} className="card" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <span style={{ fontWeight: 600, fontSize: '0.9rem' }}>Monto {idx + 1}</span>
                {montos.length > 1 && (
                  <button
                    type="button"
                    className="icon-btn danger"
                    aria-label="Quitar monto"
                    onClick={() => setMontos((prev) => prev.filter((_, i) => i !== idx))}
                  >
                    <Trash2 size={18} />
                  </button>
                )}
              </div>
              <div className="field-group">
                <label className="field-label">Descripción (ej: Cartera 1, Cartera 2)</label>
                <div className="input-wrap">
                  <input
                    value={m.descripcion}
                    maxLength={150}
                    onChange={(e) => {
                      const val = e.target.value;
                      setMontos((prev) =>
                        prev.map((row, i) => (i === idx ? { ...row, descripcion: val } : row))
                      );
                    }}
                    placeholder="Opcional"
                  />
                </div>
              </div>
              <div className="field-group">
                <label className="field-label">Monto</label>
                <div className={`input-wrap ${baseInvalida ? 'error' : ''}`}>
                  <span className="input-prefix">₡</span>
                  <input
                    type="number"
                    step="any"
                    min="0"
                    value={m.base}
                    onChange={(e) => {
                      const val = e.target.value;
                      setMontos((prev) =>
                        prev.map((row, i) => (i === idx ? { ...row, base: val } : row))
                      );
                    }}
                    placeholder="0.00"
                  />
                </div>
                {baseInvalida && <span className="field-error">Ingresá un monto válido</span>}
              </div>
            </div>
          );
        })}

        <button
          type="button"
          className="btn btn-text btn-full"
          onClick={() =>
            setMontos((prev) => [...prev, { id: generarId(), descripcion: '', base: '' }])
          }
        >
          + Agregar otro monto
        </button>

        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          <div>
            <h3 style={{ fontSize: '1rem', fontWeight: 700 }}>Interés y cuotas</h3>
            <p style={{ fontSize: '0.82rem', color: 'var(--texto-secundario)', marginTop: 2 }}>
              El interés se aplica al total de todos los montos juntos. Las cuotas son opcionales.
            </p>
          </div>

          <div className="chip-toggle-row">
            <button
              type="button"
              className={`chip-toggle ${tipoInteres === TIPO_INTERES_PORCENTAJE ? 'active' : ''}`}
              onClick={() => setTipoInteres(TIPO_INTERES_PORCENTAJE)}
            >
              % Porcentaje
            </button>
            <button
              type="button"
              className={`chip-toggle ${tipoInteres === TIPO_INTERES_MONTO ? 'active' : ''}`}
              onClick={() => setTipoInteres(TIPO_INTERES_MONTO)}
            >
              ₡ Monto fijo
            </button>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
            <div className="field-group">
              <label className="field-label">
                {esMontoFijo ? 'Interés ₡ (monto fijo)' : 'Interés %'}
              </label>
              <div className={`input-wrap ${interesInvalido ? 'error' : ''}`}>
                {esMontoFijo && <span className="input-prefix">₡</span>}
                <input
                  type="number"
                  step="any"
                  min="0"
                  value={interes}
                  onChange={(e) => setInteres(e.target.value)}
                  placeholder="0"
                />
                {!esMontoFijo && <span className="input-suffix">%</span>}
              </div>
              {interesInvalido && <span className="field-error">Sin negativos</span>}
            </div>

            <div className="field-group">
              <label className="field-label">Cuotas</label>
              <div className={`input-wrap ${cuotasInvalido ? 'error' : ''}`}>
                <input
                  type="number"
                  min="1"
                  step="1"
                  value={cuotas}
                  onChange={(e) => setCuotas(e.target.value)}
                  placeholder="Opcional"
                />
              </div>
              {cuotasInvalido && <span className="field-error">Número mayor a 0</span>}
            </div>
          </div>
        </div>

        <div className="field-group">
          <label className="field-label">Fecha límite (opcional)</label>
          <div className="input-wrap">
            <input
              type="date"
              value={fechaLimiteStr}
              onChange={(e) => setFechaLimiteStr(e.target.value)}
            />
          </div>
        </div>

        <div className={`card card-summary ${esDeuda ? '' : 'loan-summary'}`}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span style={{ fontWeight: 600 }}>
              {esDeuda ? 'Total de la deuda' : 'Total del préstamo'}
            </span>
            <span style={{ fontSize: '1.3rem', fontWeight: 700 }}>
              {formatoMoneda(totalCalculado)}
            </span>
          </div>
          <div style={{ fontSize: '0.84rem', marginTop: 4 }}>
            {cuotaNumero > 0
              ? `${formatoMoneda(sumaMontos)} + interés · ${cuotaNumero} cuotas de ${formatoMoneda(cuotaValor)}`
              : `${formatoMoneda(sumaMontos)} + interés`}
          </div>
        </div>

        <button type="submit" className="btn btn-primary btn-full" disabled={guardando}>
          {guardando
            ? 'Guardando...'
            : esEdicion
              ? 'Guardar cambios'
              : esDeuda
                ? 'Guardar deuda'
                : 'Guardar préstamo'}
        </button>
      </form>
    </div>
  );
};
