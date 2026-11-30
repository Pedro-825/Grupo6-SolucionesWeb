import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { TipoEquipo } from '../models';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class TipoEquipoService extends CrudService<TipoEquipo> {
  constructor() {
    super('tipos-equipo');
  }

  cambiarActivo(id: number, activo: boolean): Observable<TipoEquipo> {
    return this.http.patch<TipoEquipo>(`${this.base}/${id}/activo`, { activo });
  }
}
