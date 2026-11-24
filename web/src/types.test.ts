import { describe, expect, it } from 'vitest';
import {
  calcularResumenCuenta,
  calcularCuotaValor,
  CuentaItem,
  TIPO_INTERES_MONTO,
  TIPO_INTERES_PORCENTAJE,
} from './types';

function cuenta(parcial: Partial<CuentaItem> = {}): CuentaItem {
  return {
    id: 'cuenta-1',
    nombre: 'Prueba',
    fechaLimite: null,
    tipoInteres: TIPO_INTERES_PORCENTAJE,
    interesPorcentaje: 0,
    interesMonto: 0,
    cantidadCuotas: null,
    fechaFinalizacion: null,
    fechaCreacion: 0,
    montos: [],
    movimientos: [],
    ...parcial,
  };
}

describe('cálculo de cuentas', () => {
  it('suma los montos base', () => {
    const res = calcularResumenCuenta(cuenta({
      montos: [
        { id: 'a', descripcion: 'A', montoBase: 20000 },
        { id: 'b', descripcion: 'B', montoBase: 20000 },
      ],
    }));
    expect(res.sumaMontos).toBe(40000);
    expect(res.total).toBe(40000);
    expect(res.saldoPendiente).toBe(40000);
  });

  it('aplica interés por porcentaje', () => {
    const res = calcularResumenCuenta(cuenta({
      tipoInteres: TIPO_INTERES_PORCENTAJE,
      interesPorcentaje: 10,
      montos: [{ id: 'a', descripcion: 'A', montoBase: 1000 }],
    }));
    expect(res.total).toBe(1100);
  });

  it('aplica interés por monto fijo', () => {
    const res = calcularResumenCuenta(cuenta({
      tipoInteres: TIPO_INTERES_MONTO,
      interesMonto: 250,
      montos: [{ id: 'a', descripcion: 'A', montoBase: 1000 }],
    }));
    expect(res.total).toBe(1250);
  });

  it('calcula saldo, progreso y lo limita entre 0 y 1', () => {
    const res = calcularResumenCuenta(cuenta({
      montos: [{ id: 'a', descripcion: 'A', montoBase: 1000 }],
      movimientos: [{ id: 'p', monto: 400, fecha: 0, nota: '' }],
    }));
    expect(res.totalPagado).toBe(400);
    expect(res.saldoPendiente).toBe(600);
    expect(res.progreso).toBeCloseTo(0.4);

    const excedido = calcularResumenCuenta(cuenta({
      montos: [{ id: 'a', descripcion: 'A', montoBase: 1000 }],
      movimientos: [{ id: 'p', monto: 2000, fecha: 0, nota: '' }],
    }));
    expect(excedido.progreso).toBe(1);
  });

  it('divide el total en cuotas', () => {
    expect(calcularCuotaValor(1200, 4)).toBe(300);
    expect(calcularCuotaValor(1200, 0)).toBe(0);
    expect(calcularCuotaValor(1200, null)).toBe(0);
  });
});
