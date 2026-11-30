import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { API_URL } from '../api.config';
import { LoginResponse, Usuario } from '../models';

const TOKEN_KEY = 'mantenia_token';
const USUARIO_KEY = 'mantenia_usuario';

/** Maneja la sesión: guarda el token JWT y el usuario en localStorage. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  private token = signal<string | null>(localStorage.getItem(TOKEN_KEY));
  private usuario = signal<Usuario | null>(this.leerUsuario());

  readonly usuarioActual = this.usuario.asReadonly();

  login(correo: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${API_URL}/auth/login`, { correo, password }).pipe(
      tap(res => {
        localStorage.setItem(TOKEN_KEY, res.token);
        this.guardarUsuario(res.usuario);
        this.token.set(res.token);
      })
    );
  }

  /** Vuelve a leer los datos del usuario desde la BD (GET /auth/me). */
  refrescarUsuario(): Observable<Usuario> {
    return this.http.get<Usuario>(`${API_URL}/auth/me`).pipe(tap(u => this.guardarUsuario(u)));
  }

  /** Cierra la sesión: borra el token y vuelve al login. */
  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USUARIO_KEY);
    this.token.set(null);
    this.usuario.set(null);
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return this.token();
  }

  esAdmin(): boolean {
    return this.usuario()?.rol === 'ADMIN';
  }

  esTecnico(): boolean {
    return this.usuario()?.rol === 'TECNICO';
  }

  /** Hay token y todavía no venció (se lee el campo "exp" del JWT). */
  tieneTokenValido(): boolean {
    const t = this.token();
    if (!t) return false;
    try {
      const payload = JSON.parse(atob(t.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
      return payload.exp * 1000 > Date.now();
    } catch {
      return false;
    }
  }

  private guardarUsuario(u: Usuario): void {
    localStorage.setItem(USUARIO_KEY, JSON.stringify(u));
    this.usuario.set(u);
  }

  private leerUsuario(): Usuario | null {
    try {
      return JSON.parse(localStorage.getItem(USUARIO_KEY) ?? 'null');
    } catch {
      return null;
    }
  }
}
