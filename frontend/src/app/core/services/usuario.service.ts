import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Usuario } from '../models';
import { CrudService } from './crud.service';

@Injectable({ providedIn: 'root' })
export class UsuarioService extends CrudService<Usuario> {
  constructor() {
    super('usuarios');
  }

  /** Técnicos activos (para asignar órdenes). */
  tecnicosActivos(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(`${this.base}/tecnicos`);
  }

  cambiarEstado(id: number, estado: string): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.base}/${id}/estado`, { estado });
  }
}
