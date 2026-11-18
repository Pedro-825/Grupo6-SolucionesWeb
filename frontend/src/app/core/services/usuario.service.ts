import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { Usuario } from '../models/usuario.models';

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private http = inject(HttpClient);
  private base = `${API_URL}/usuarios`;

  listar(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.base);
  }

  tecnicosActivos(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(`${this.base}/tecnicos`);
  }

  obtener(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.base}/${id}`);
  }

  crear(body: any): Observable<Usuario> {
    return this.http.post<Usuario>(this.base, body);
  }

  actualizar(id: number, body: any): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.base}/${id}`, body);
  }

  cambiarEstado(id: number, estado: string): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.base}/${id}/estado`, { estado });
  }
}
