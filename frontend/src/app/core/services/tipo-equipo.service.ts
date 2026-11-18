import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { TipoEquipo } from '../models/catalogo.models';

@Injectable({ providedIn: 'root' })
export class TipoEquipoService {
  private http = inject(HttpClient);
  private base = `${API_URL}/tipos-equipo`;

  listar(): Observable<TipoEquipo[]> {
    return this.http.get<TipoEquipo[]>(this.base);
  }

  crear(body: any): Observable<TipoEquipo> {
    return this.http.post<TipoEquipo>(this.base, body);
  }

  actualizar(id: number, body: any): Observable<TipoEquipo> {
    return this.http.put<TipoEquipo>(`${this.base}/${id}`, body);
  }

  cambiarActivo(id: number, activo: boolean): Observable<TipoEquipo> {
    return this.http.patch<TipoEquipo>(`${this.base}/${id}/activo`, { activo });
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
