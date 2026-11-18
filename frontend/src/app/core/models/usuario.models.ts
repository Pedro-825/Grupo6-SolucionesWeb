export interface Usuario {
  idUsuario: number;
  codigoUpn: string;
  nombre: string;
  correo: string;
  rol: string;
  estado: string;
}

export interface UsuarioRequest {
  codigoUpn: string;
  nombre: string;
  correo: string;
  password?: string;
  rol: string;
  estado?: string;
}

export const ROLES = ['ADMIN', 'TECNICO'];
export const ESTADOS_USUARIO = ['ACTIVO', 'INACTIVO'];
