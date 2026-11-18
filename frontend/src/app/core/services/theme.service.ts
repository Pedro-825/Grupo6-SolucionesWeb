import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  private esOscuro = signal<boolean>(false);
  readonly oscuro = this.esOscuro.asReadonly();

  constructor() {
    const guardado = localStorage.getItem('mantenia_tema');
    this.esOscuro.set(guardado === 'oscuro');
    this.aplicar();
  }

  alternar(): void {
    this.esOscuro.update(v => !v);
    this.aplicar();
  }

  private aplicar(): void {
    const tema = this.esOscuro() ? 'dark' : 'light';
    document.documentElement.setAttribute('data-theme', tema);
    localStorage.setItem('mantenia_tema', tema);
  }
}
