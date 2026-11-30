// Modelos de datos: reflejan los JSON que devuelve la API (backend Spring Boot).

export interface Usuario {
  idUsuario: number;
  codigoUpn: string;
  nombre: string;
  correo: string;
  rol: string;
  estado: string;
  ordenesAbiertas: number;
}

export interface LoginResponse {
  token: string;
  usuario: Usuario;
}

export interface TipoEquipo {
  idTipoEquipo: number;
  nombre: string;
  descripcion?: string;
  activo: boolean;
  totalEquipos: number;
}

export interface Ubicacion {
  idUbicacion: number;
  nombre: string;
  sede: string;
  piso: string;
  referencia?: string;
  activo: boolean;
  totalEquipos: number;
}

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

export interface CerrarOrdenRequest {
  diagnostico: string;
  solucion: string;
  costoManoObra: number;
}

export interface Conteo {
  estado: string;
  total: number;
}

export interface DashboardResumen {
  totalEquipos: number;
  equiposOperativos: number;
  ordenesAbiertas: number;
  mantenimientosVencidos: number;
  costoMes: number;
  costoTotal: number;
  equiposPorEstado: Conteo[];
  ordenesPorEstado: Conteo[];
  ordenesVencidas: OrdenTrabajo[];
  ordenesRecientes: OrdenTrabajo[];
}

// Valores permitidos (iguales a los enums del backend).
export const ESTADOS_EQUIPO = ['OPERATIVO', 'EN_MANTENIMIENTO', 'FUERA_DE_SERVICIO'];
export const ESTADOS_ORDEN = ['PENDIENTE', 'EN_PROCESO', 'CERRADA'];
export const TIPOS_ORDEN = ['PREVENTIVO', 'CORRECTIVO'];
export const PRIORIDADES = ['BAJA', 'MEDIA', 'ALTA'];
export const ROLES = ['ADMIN', 'TECNICO'];
export const ESTADOS_USUARIO = ['ACTIVO', 'INACTIVO'];
