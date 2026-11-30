import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Equipo, OrdenTrabajo } from '../models';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class EquipoService extends CrudService<Equipo> {
  constructor() {
    super('equipos');
  }

  /** Historial de órdenes de un equipo. */
  ordenes(id: number): Observable<OrdenTrabajo[]> {
    return this.http.get<OrdenTrabajo[]>(`${this.base}/${id}/ordenes`);
  }
}
