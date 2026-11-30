import { Component, EventEmitter, Output, OnInit, inject } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { filter } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { ThemeService } from '../../core/services/theme.service';
import { Icon } from '../../shared/icon/icon';

@Component({
  selector: 'app-topbar',
  standalone: true,
  imports: [Icon],
  templateUrl: './topbar.html',
  styleUrl: './topbar.scss'
})
export class Topbar implements OnInit {
  @Output() abrirMenu = new EventEmitter<void>();

  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);
  protected readonly theme = inject(ThemeService);

  titulo = 'Dashboard';

  /** El título sale del campo "data.titulo" de la ruta activa (app.routes.ts). */
  ngOnInit(): void {
    this.router.events.pipe(filter(e => e instanceof NavigationEnd)).subscribe(() => this.actualizarTitulo());
    this.actualizarTitulo();
  }

  private actualizarTitulo(): void {
    let ruta = this.router.routerState.snapshot.root;
    while (ruta.firstChild) ruta = ruta.firstChild;
    this.titulo = ruta.data['titulo'] ?? 'Dashboard';
  }
}
