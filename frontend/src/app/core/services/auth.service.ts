import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { API_URL } from '../api.config';
import { LoginRequest, LoginResponse, UsuarioSesion } from '../models/auth.models';

const TOKEN_KEY = 'mantenia_token';
const USUARIO_KEY = 'mantenia_usuario';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);

  private token = signal<string | null>(this.leerToken());
  private usuario = signal<UsuarioSesion | null>(this.leerUsuario());

  readonly tokenValue = this.token.asReadonly();
  readonly usuarioActual = this.usuario.asReadonly();

  login(credenciales: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${API_URL}/auth/login`, credenciales).pipe(
      tap(res => {
        localStorage.setItem(TOKEN_KEY, res.token);
        localStorage.setItem(USUARIO_KEY, JSON.stringify(res.usuario));
        this.token.set(res.token);
        this.usuario.set(res.usuario);
      })
    );
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USUARIO_KEY);
    this.token.set(null);
    this.usuario.set(null);
  }

  getToken(): string | null {
    return this.token();
  }

  estaLogueado(): boolean {
    return this.tieneTokenValido();
  }

  esAdmin(): boolean {
    return this.usuario()?.rol === 'ADMIN';
  }

  esTecnico(): boolean {
    return this.usuario()?.rol === 'TECNICO';
  }

  tieneTokenValido(): boolean {
    const t = this.token();
    if (!t) return false;
    try {
      const payload = this.decodificar(t);
      return payload.exp * 1000 > Date.now();
    } catch {
      return false;
    }
  }

  private leerToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  private leerUsuario(): UsuarioSesion | null {
    const raw = localStorage.getItem(USUARIO_KEY);
    try {
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  }

  private decodificar(token: string): any {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const json = decodeURIComponent(
      atob(base64)
        .split('')
        .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    return JSON.parse(json);
  }
}
