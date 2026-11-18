export interface UsuarioSesion {
  idUsuario: number;
  nombre: string;
  correo: string;
  rol: string;
}

export interface LoginRequest {
  correo: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tipo: string;
  expiraEn: number;
  usuario: UsuarioSesion;
}
