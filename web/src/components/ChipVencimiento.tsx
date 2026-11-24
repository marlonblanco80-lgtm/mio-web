import React from 'react';
import { AlertTriangle, Calendar, CheckCircle2, Clock } from 'lucide-react';
import { obtenerEstadoVencimiento } from '../utils/formatos';

interface Props {
  fechaLimite: number | null;
  saldo: number;
}

export const ChipVencimiento: React.FC<Props> = ({ fechaLimite, saldo }) => {
  const estado = obtenerEstadoVencimiento(fechaLimite, saldo);

  let texto = '';
  let color = '#616161';
  let bg = 'rgba(97, 97, 97, 0.12)';
  let icono = <Clock size={14} />;

  switch (estado.tipo) {
    case 'PAGADA':
      texto = 'Pagada';
      color = '#1B5E20';
      bg = 'rgba(27, 94, 32, 0.12)';
      icono = <CheckCircle2 size={14} />;
      break;
    case 'VENCIDA':
      texto = 'Vencida';
      color = '#C62828';
      bg = 'rgba(198, 40, 40, 0.12)';
      icono = <AlertTriangle size={14} />;
      break;
    case 'VENCE_HOY':
      texto = 'Vence hoy';
      color = '#C62828';
      bg = 'rgba(198, 40, 40, 0.12)';
      icono = <AlertTriangle size={14} />;
      break;
    case 'POR_VENCER':
      texto = estado.dias === 1 ? 'Falta 1 día' : `Faltan ${estado.dias} días`;
      color = '#616161';
      bg = 'rgba(97, 97, 97, 0.12)';
      icono = <Calendar size={14} />;
      break;
    case 'SIN_FECHA':
      texto = 'Sin fecha límite';
      color = '#616161';
      bg = 'rgba(97, 97, 97, 0.12)';
      icono = <Clock size={14} />;
      break;
  }

  return (
    <span className="chip" style={{ color, backgroundColor: bg }}>
      {icono}
      {texto}
    </span>
  );
};
