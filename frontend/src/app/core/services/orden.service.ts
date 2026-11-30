import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { CerrarOrdenRequest, OrdenTrabajo } from '../models';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class OrdenService extends CrudService<OrdenTrabajo> {
  constructor() {
    super('ordenes');
  }

  /** Órdenes asignadas al usuario logueado (vista del técnico). */
  misOrdenes(): Observable<OrdenTrabajo[]> {
    return this.http.get<OrdenTrabajo[]>(`${this.base}/mias`);
  }

  iniciar(id: number): Observable<OrdenTrabajo> {
    return this.http.patch<OrdenTrabajo>(`${this.base}/${id}/iniciar`, {});
  }

  cerrar(id: number, body: CerrarOrdenRequest): Observable<OrdenTrabajo> {
    return this.http.patch<OrdenTrabajo>(`${this.base}/${id}/cerrar`, body);
  }
}
