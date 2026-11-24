import { describe, expect, it } from 'vitest';
import {
  formatoMoneda,
  formatoFecha,
  formatoFechaHora,
  millisAInputDate,
  inputDateAMillis,
  obtenerEstadoVencimiento,
  parsearMonto,
} from './formatos';

function diaLocal(offset: number): number {
  const ahora = new Date();
  return new Date(
    ahora.getFullYear(),
    ahora.getMonth(),
    ahora.getDate() + offset,
    0, 0, 0, 0
  ).getTime();
}

describe('formatos de dinero', () => {
  it('muestra colones con dos decimales', () => {
    expect(formatoMoneda(0)).toBe('₡ 0,00');
    expect(formatoMoneda(12.5)).toBe('₡ 12,50');
  });

  it('convierte textos con coma decimal', () => {
    expect(parsearMonto('1234,50')).toBe(1234.5);
    expect(parsearMonto(' 42 ')).toBe(42);
    expect(parsearMonto('abc')).toBeNull();
    expect(parsearMonto('')).toBeNull();
  });
});

describe('formatos de fecha', () => {
  const millis = new Date(2026, 0, 15, 14, 5, 0, 0).getTime();

  it('formatea fecha y hora en español', () => {
    expect(formatoFecha(millis)).toBe('15/01/2026');
    expect(formatoFechaHora(millis)).toBe('15/01/2026 14:05');
  });

  it('convierte entre fecha de input y milisegundos', () => {
    expect(millisAInputDate(millis)).toBe('2026-01-15');
    expect(millisAInputDate(null)).toBe('');
    expect(inputDateAMillis('2026-01-15')).toBe(new Date(2026, 0, 15).getTime());
    expect(inputDateAMillis('')).toBeNull();
    expect(inputDateAMillis('2026-00-15')).toBeNull();
  });
});

describe('estado de vencimiento', () => {
  it('marca como pagada aunque esté vencida', () => {
    expect(obtenerEstadoVencimiento(diaLocal(-1), 0)).toEqual({ tipo: 'PAGADA' });
  });

  it('marca sin fecha cuando no hay fecha límite', () => {
    expect(obtenerEstadoVencimiento(null, 100)).toEqual({ tipo: 'SIN_FECHA' });
  });

  it('distingue vencida, hoy y próxima', () => {
    expect(obtenerEstadoVencimiento(diaLocal(-1), 100)).toEqual({ tipo: 'VENCIDA' });
    expect(obtenerEstadoVencimiento(diaLocal(0), 100)).toEqual({ tipo: 'VENCE_HOY' });
    expect(obtenerEstadoVencimiento(diaLocal(3), 100)).toEqual({ tipo: 'POR_VENCER', dias: 3 });
  });
});
