export const TIPO_INTERES_PORCENTAJE = 'PORCENTAJE' as const;
export const TIPO_INTERES_MONTO = 'MONTO' as const;
export type TipoInteres = typeof TIPO_INTERES_PORCENTAJE | typeof TIPO_INTERES_MONTO;

export interface MontoItem {
  id: string;
  descripcion: string;
  montoBase: number;
}

export interface MovimientoItem {
  id: string;
  monto: number;
  fecha: number; // epoch millis
  nota: string;
}

export interface CuentaItem {
  id: string;
  nombre: string;
  fechaLimite: number | null;
  tipoInteres: TipoInteres;
  interesPorcentaje: number;
  interesMonto: number;
  cantidadCuotas: number | null;
  fechaFinalizacion: number | null;
  fechaCreacion: number;
  montos: MontoItem[];
  movimientos: MovimientoItem[]; // abonos (en deudas) o cobros (en préstamos)
}

export interface UserProfile {
  nombre: string;
  email: string;
  telefono: string;
  ciudad: string;
  fechaNacimiento: number | null;
  fotoUrl: string;
  notificaciones: boolean;
}

export function calcularSumaMontos(montos: MontoItem[]): number {
  return montos.reduce((acc, m) => acc + (Number(m.montoBase) || 0), 0);
}

export function calcularTotalConInteres(cuenta: Pick<CuentaItem, 'tipoInteres' | 'interesPorcentaje' | 'interesMonto'>, sumaMontos: number): number {
  if (cuenta.tipoInteres === TIPO_INTERES_MONTO) {
    return sumaMontos + (Number(cuenta.interesMonto) || 0);
  }
  return sumaMontos + (sumaMontos * (Number(cuenta.interesPorcentaje) || 0)) / 100.0;
}

export function calcularTotalMovimientos(movimientos: MovimientoItem[]): number {
  return movimientos.reduce((acc, m) => acc + (Number(m.monto) || 0), 0);
}

export function calcularCuotaValor(total: number, cantidadCuotas: number | null): number {
  const n = cantidadCuotas ?? 0;
  return n > 0 ? total / n : 0;
}

export function calcularResumenCuenta(cuenta: CuentaItem) {
  const sumaMontos = calcularSumaMontos(cuenta.montos);
  const total = calcularTotalConInteres(cuenta, sumaMontos);
  const totalPagado = calcularTotalMovimientos(cuenta.movimientos);
  const saldoPendiente = total - totalPagado;
  const progreso = total > 0 ? Math.min(1, Math.max(0, totalPagado / total)) : 0;
  return {
    sumaMontos,
    total,
    totalPagado,
    saldoPendiente,
    progreso,
  };
}
