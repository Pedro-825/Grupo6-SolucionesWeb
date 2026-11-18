import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { CerrarOrdenRequest, OrdenTrabajo } from '../models/orden.models';

@Injectable({ providedIn: 'root' })
export class OrdenService {
  private http = inject(HttpClient);
  private base = `${API_URL}/ordenes`;

  listar(filtros: { estado?: string; idTecnico?: number; texto?: string } = {}): Observable<OrdenTrabajo[]> {
    let params = new HttpParams();
    if (filtros.estado) params = params.set('estado', filtros.estado);
    if (filtros.idTecnico) params = params.set('idTecnico', filtros.idTecnico);
    if (filtros.texto) params = params.set('texto', filtros.texto);
    return this.http.get<OrdenTrabajo[]>(this.base, { params });
  }

  misOrdenes(): Observable<OrdenTrabajo[]> {
    return this.http.get<OrdenTrabajo[]>(`${this.base}/mias`);
  }

  obtener(id: number): Observable<OrdenTrabajo> {
    return this.http.get<OrdenTrabajo>(`${this.base}/${id}`);
  }

  crear(body: any): Observable<OrdenTrabajo> {
    return this.http.post<OrdenTrabajo>(this.base, body);
  }

  actualizar(id: number, body: any): Observable<OrdenTrabajo> {
    return this.http.put<OrdenTrabajo>(`${this.base}/${id}`, body);
  }

  iniciar(id: number): Observable<OrdenTrabajo> {
    return this.http.patch<OrdenTrabajo>(`${this.base}/${id}/iniciar`, {});
  }

  cerrar(id: number, body: CerrarOrdenRequest): Observable<OrdenTrabajo> {
    return this.http.patch<OrdenTrabajo>(`${this.base}/${id}/cerrar`, body);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
