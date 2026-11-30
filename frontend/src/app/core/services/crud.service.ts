import { HttpClient, HttpParams } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';

/**
 * Base de los servicios HTTP: trae las 5 operaciones comunes (listar, obtener,
 * crear, actualizar, eliminar). Cada servicio solo indica su ruta y agrega lo propio.
 */
export abstract class CrudService<T> {
  protected readonly http = inject(HttpClient);
  protected readonly base: string;

  constructor(recurso: string) {
    this.base = `${API_URL}/${recurso}`;
  }

  /** Los filtros vacios (undefined o '') no se envian a la API. */
  listar(filtros: Record<string, string | number | undefined> = {}): Observable<T[]> {
    let params = new HttpParams();
    for (const [clave, valor] of Object.entries(filtros)) {
      if (valor !== undefined && valor !== '') params = params.set(clave, valor);
    }
    return this.http.get<T[]>(this.base, { params });
  }

  obtener(id: number): Observable<T> {
    return this.http.get<T>(`${this.base}/${id}`);
  }

  crear(body: unknown): Observable<T> {
    return this.http.post<T>(this.base, body);
  }

  actualizar(id: number, body: unknown): Observable<T> {
    return this.http.put<T>(`${this.base}/${id}`, body);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
