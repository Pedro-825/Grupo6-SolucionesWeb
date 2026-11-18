import { OrdenTrabajo } from './orden.models';

export interface EstadoConteo {
  estado: string;
  total: number;
}

export interface DashboardResumen {
  totalEquipos: number;
  equiposOperativos: number;
  ordenesAbiertas: number;
  mantenimientosVencidos: number;
  costoMes: number;
  ordenesPorEstado: EstadoConteo[];
  ordenesRecientes: OrdenTrabajo[];
}
