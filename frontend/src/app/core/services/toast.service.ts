import { Injectable, signal } from '@angular/core';

export type TipoToast = 'exito' | 'error' | 'info';

export interface Toast {
  id: number;
  tipo: TipoToast;
  mensaje: string;
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  private lista = signal<Toast[]>([]);
  readonly toasts = this.lista.asReadonly();
  private contador = 0;

  mostrar(mensaje: string, tipo: TipoToast = 'info'): void {
    const toast: Toast = { id: ++this.contador, tipo, mensaje };
    this.lista.update(a => [...a, toast]);
    setTimeout(() => this.quitar(toast.id), 4000);
  }

  quitar(id: number): void {
    this.lista.update(a => a.filter(t => t.id !== id));
  }
}
