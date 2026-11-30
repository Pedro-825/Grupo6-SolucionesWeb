import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Ubicacion } from '../models';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class UbicacionService extends CrudService<Ubicacion> {
  constructor() {
    super('ubicaciones');
  }

  cambiarActivo(id: number, activo: boolean): Observable<Ubicacion> {
    return this.http.patch<Ubicacion>(`${this.base}/${id}/activo`, { activo });
  }
}
