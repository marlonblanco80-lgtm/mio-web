const formatoNumeroCR = new Intl.NumberFormat('es-CR', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

export function formatoMoneda(valor: number): string {
  return `₡ ${formatoNumeroCR.format(valor)}`;
}

export function formatoFecha(millis: number): string {
  const d = new Date(millis);
  const dd = String(d.getDate()).padStart(2, '0');
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  const yyyy = d.getFullYear();
  return `${dd}/${mm}/${yyyy}`;
}

export function formatoFechaHora(millis: number): string {
  const d = new Date(millis);
  const hh = String(d.getHours()).padStart(2, '0');
  const min = String(d.getMinutes()).padStart(2, '0');
  return `${formatoFecha(millis)} ${hh}:${min}`;
}

export function millisAInputDate(millis: number | null): string {
  if (!millis) return '';
  const d = new Date(millis);
  const yyyy = d.getFullYear();
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  const dd = String(d.getDate()).padStart(2, '0');
  return `${yyyy}-${mm}-${dd}`;
}

export function inputDateAMillis(value: string): number | null {
  if (!value) return null;
  const [yyyy, mm, dd] = value.split('-').map(Number);
  if (!yyyy || !mm || !dd) return null;
  return new Date(yyyy, mm - 1, dd, 0, 0, 0, 0).getTime();
}

export function hoyMillis(): number {
  const now = new Date();
  return new Date(now.getFullYear(), now.getMonth(), now.getDate(), 0, 0, 0, 0).getTime();
}

export function diasHasta(millis: number): number {
  const ahora = new Date();
  const hoy = new Date(ahora.getFullYear(), ahora.getMonth(), ahora.getDate());
  const d = new Date(millis);
  const venc = new Date(d.getFullYear(), d.getMonth(), d.getDate());
  return Math.round((venc.getTime() - hoy.getTime()) / (1000 * 60 * 60 * 24));
}

export type EstadoVencimiento =
  | { tipo: 'PAGADA' }
  | { tipo: 'VENCIDA' }
  | { tipo: 'VENCE_HOY' }
  | { tipo: 'POR_VENCER'; dias: number }
  | { tipo: 'SIN_FECHA' };

export function obtenerEstadoVencimiento(fechaLimite: number | null, saldo: number): EstadoVencimiento {
  if (saldo <= 0) return { tipo: 'PAGADA' };
  if (!fechaLimite) return { tipo: 'SIN_FECHA' };
  const dias = diasHasta(fechaLimite);
  if (dias < 0) return { tipo: 'VENCIDA' };
  if (dias === 0) return { tipo: 'VENCE_HOY' };
  return { tipo: 'POR_VENCER', dias };
}

export function parsearMonto(texto: string): number | null {
  const limpio = texto.trim().replace(',', '.');
  if (!limpio) return null;
  const num = Number(limpio);
  return Number.isFinite(num) ? num : null;
}

export function generarId(): string {
  if (typeof crypto !== 'undefined' && crypto.randomUUID) {
    return crypto.randomUUID();
  }
  return `${Date.now()}-${Math.random().toString(36).slice(2, 9)}`;
}
