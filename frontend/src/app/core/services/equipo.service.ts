import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { Equipo } from '../models/equipo.models';
import { OrdenTrabajo } from '../models/orden.models';

@Injectable({ providedIn: 'root' })
export class EquipoService {
  private http = inject(HttpClient);
  private base = `${API_URL}/equipos`;

  listar(filtros: { texto?: string; estado?: string; idTipo?: number; idUbicacion?: number } = {}): Observable<Equipo[]> {
    let params = new HttpParams();
    if (filtros.texto) params = params.set('texto', filtros.texto);
    if (filtros.estado) params = params.set('estado', filtros.estado);
    if (filtros.idTipo) params = params.set('idTipo', filtros.idTipo);
    if (filtros.idUbicacion) params = params.set('idUbicacion', filtros.idUbicacion);
    return this.http.get<Equipo[]>(this.base, { params });
  }

  obtener(id: number): Observable<Equipo> {
    return this.http.get<Equipo>(`${this.base}/${id}`);
  }

  ordenes(id: number): Observable<OrdenTrabajo[]> {
    return this.http.get<OrdenTrabajo[]>(`${this.base}/${id}/ordenes`);
  }

  crear(body: any): Observable<Equipo> {
    return this.http.post<Equipo>(this.base, body);
  }

  actualizar(id: number, body: any): Observable<Equipo> {
    return this.http.put<Equipo>(`${this.base}/${id}`, body);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
