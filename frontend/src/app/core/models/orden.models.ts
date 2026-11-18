export interface OrdenTrabajo {
  idOrdenTrabajo: number;
  codigo: string;
  descripcion: string;
  tipo: string;
  estado: string;
  prioridad: string;
  fechaCreacion: string;
  fechaProgramada?: string;
  fechaCierre?: string;
  diagnostico?: string;
  solucion?: string;
  costo: number;
  observacion?: string;
  idEquipo: number;
  equipoCodigo: string;
  equipoNombre: string;
  idTecnico?: number;
  tecnicoNombre?: string;
}

export interface OrdenRequest {
  idEquipo: number;
  idTecnico?: number;
  tipo: string;
  prioridad?: string;
  descripcion: string;
  fechaProgramada?: string;
  observacion?: string;
}

export interface CerrarOrdenRequest {
  diagnostico: string;
  solucion: string;
  costoManoObra: number;
}

export const ESTADOS_ORDEN = ['PENDIENTE', 'EN_PROCESO', 'CERRADA'];
export const TIPOS_ORDEN = ['PREVENTIVO', 'CORRECTIVO'];
export const PRIORIDADES = ['BAJA', 'MEDIA', 'ALTA'];
