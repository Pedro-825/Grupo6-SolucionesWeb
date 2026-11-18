import { Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { Icon } from '../../shared/icon/icon';

interface ItemMenu {
  ruta: string;
  etiqueta: string;
  icono: string;
  soloAdmin?: boolean;
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, Icon],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.scss'
})
export class Sidebar {
  @Input() abierto = false;
  @Output() cerrar = new EventEmitter<void>();

  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  items: ItemMenu[] = [
    { ruta: '/dashboard', etiqueta: 'Dashboard', icono: 'dashboard' },
    { ruta: '/equipos', etiqueta: 'Equipos', icono: 'equipos' },
    { ruta: '/ordenes', etiqueta: 'Órdenes', icono: 'ordenes' },
    { ruta: '/tipos-equipo', etiqueta: 'Tipos de equipo', icono: 'tipos' },
    { ruta: '/ubicaciones', etiqueta: 'Ubicaciones', icono: 'ubicaciones' },
    { ruta: '/usuarios', etiqueta: 'Usuarios', icono: 'usuarios', soloAdmin: true },
    { ruta: '/ajustes', etiqueta: 'Ajustes', icono: 'ajustes' }
  ];

  get itemsVisibles(): ItemMenu[] {
    return this.items.filter(i => !i.soloAdmin || this.auth.esAdmin());
  }

  get nombre(): string {
    return this.auth.usuarioActual()?.nombre ?? '';
  }

  get rol(): string {
    return this.auth.usuarioActual()?.rol ?? '';
  }

  protected navegar(item: ItemMenu): void {
    this.router.navigate([item.ruta]);
    this.cerrar.emit();
  }

  protected cerrarSesion(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
