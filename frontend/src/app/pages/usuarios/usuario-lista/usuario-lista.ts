import { Component, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { UsuarioService } from '../../../core/services/usuario.service';
import { AuthService } from '../../../core/services/auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { Usuario } from '../../../core/models/usuario.models';
import { BadgeEstado } from '../../../shared/components/badge-estado/badge-estado';
import { EmptyState } from '../../../shared/components/empty-state/empty-state';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-usuario-lista',
  standalone: true,
  imports: [CommonModule, RouterLink, BadgeEstado, EmptyState, Icon],
  templateUrl: './usuario-lista.html',
  styleUrl: './usuario-lista.scss'
})
export class UsuarioListaPage implements OnInit {
  private readonly usuarioService = inject(UsuarioService);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);
  protected readonly router = inject(Router);

  readonly usuarios = signal<Usuario[]>([]);
  readonly cargando = signal(true);

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    this.cargando.set(true);
    this.usuarioService.listar().subscribe({
      next: (u) => {
        this.usuarios.set(u);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  protected esYo(u: Usuario): boolean {
    return u.correo === this.auth.usuarioActual()?.correo;
  }

  protected alternar(u: Usuario): void {
    const nuevo = u.estado === 'ACTIVO' ? 'INACTIVO' : 'ACTIVO';
    this.usuarioService.cambiarEstado(u.idUsuario, nuevo).subscribe({
      next: () => {
        this.toast.mostrar(nuevo === 'ACTIVO' ? 'Usuario activado.' : 'Usuario desactivado.', 'exito');
        this.cargar();
      }
    });
  }
}
