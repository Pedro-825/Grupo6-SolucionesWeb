export interface Equipo {
  idEquipo: number;
  codigo: string;
  nombre: string;
  marca?: string;
  modelo?: string;
  serie?: string;
  fechaAdquisicion?: string;
  fechaUltimoMantenimiento?: string;
  estado: string;
  idTipoEquipo: number;
  tipoEquipo: string;
  idUbicacion: number;
  ubicacion: string;
}

export interface EquipoRequest {
  codigo: string;
  nombre: string;
  marca?: string;
  modelo?: string;
  serie?: string;
  fechaAdquisicion?: string;
  fechaUltimoMantenimiento?: string;
  estado?: string;
  idTipoEquipo: number;
  idUbicacion: number;
}

export const ESTADOS_EQUIPO = ['OPERATIVO', 'EN_MANTENIMIENTO', 'FUERA_DE_SERVICIO'];
