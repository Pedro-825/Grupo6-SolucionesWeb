import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { Ubicacion } from '../models/catalogo.models';

@Injectable({ providedIn: 'root' })
export class UbicacionService {
  private http = inject(HttpClient);
  private base = `${API_URL}/ubicaciones`;

  listar(): Observable<Ubicacion[]> {
    return this.http.get<Ubicacion[]>(this.base);
  }

  crear(body: any): Observable<Ubicacion> {
    return this.http.post<Ubicacion>(this.base, body);
  }

  actualizar(id: number, body: any): Observable<Ubicacion> {
    return this.http.put<Ubicacion>(`${this.base}/${id}`, body);
  }

  cambiarActivo(id: number, activo: boolean): Observable<Ubicacion> {
    return this.http.patch<Ubicacion>(`${this.base}/${id}/activo`, { activo });
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
