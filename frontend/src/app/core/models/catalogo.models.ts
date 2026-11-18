export interface TipoEquipo {
  idTipoEquipo: number;
  nombre: string;
  descripcion?: string;
  activo: boolean;
}

export interface Ubicacion {
  idUbicacion: number;
  nombre: string;
  sede: string;
  piso: string;
  referencia?: string;
  activo: boolean;
}
