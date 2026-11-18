import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Subject, debounceTime } from 'rxjs';
import { OrdenService } from '../../../core/services/orden.service';
import { UsuarioService } from '../../../core/services/usuario.service';
import { AuthService } from '../../../core/services/auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { OrdenTrabajo, ESTADOS_ORDEN } from '../../../core/models/orden.models';
import { Usuario } from '../../../core/models/usuario.models';
import { BadgeEstado } from '../../../shared/components/badge-estado/badge-estado';
import { ConfirmDialog } from '../../../shared/components/confirm-dialog/confirm-dialog';
import { EmptyState } from '../../../shared/components/empty-state/empty-state';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-orden-lista',
  standalone: true,
  imports: [CommonModule, RouterLink, BadgeEstado, ConfirmDialog, EmptyState, Icon],
  templateUrl: './orden-lista.html',
  styleUrl: './orden-lista.scss'
})
export class OrdenListaPage implements OnInit, OnDestroy {
  private readonly ordenService = inject(OrdenService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);
  protected readonly router = inject(Router);

  private readonly busqueda$ = new Subject<string>();
  private sub?: { unsubscribe(): void };

  readonly ordenes = signal<OrdenTrabajo[]>([]);
  readonly tecnicos = signal<Usuario[]>([]);
  readonly cargando = signal(true);
  readonly estados = ESTADOS_ORDEN;

  texto = '';
  estado = '';
  idTecnico = '';

  dialogAbierto = false;
  eliminando = false;
  ordenAEliminar: OrdenTrabajo | null = null;

  ngOnInit(): void {
    this.sub = this.busqueda$.pipe(debounceTime(300)).subscribe(() => this.cargar());
    if (this.auth.esAdmin()) {
      this.usuarioService.tecnicosActivos().subscribe(t => this.tecnicos.set(t));
    }
    this.cargar();
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }

  protected filtrarTexto(valor: string): void {
    this.texto = valor;
    this.busqueda$.next(valor);
  }

  protected filtrar(): void {
    this.cargar();
  }

  protected limpiar(): void {
    this.texto = '';
    this.estado = '';
    this.idTecnico = '';
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);

    const peticion = this.auth.esTecnico()
      ? this.ordenService.misOrdenes()
      : this.ordenService.listar({
          texto: this.texto || undefined,
          estado: this.estado || undefined,
          idTecnico: this.idTecnico ? Number(this.idTecnico) : undefined
        });

    peticion.subscribe({
      next: (ordenes) => {
        this.ordenes.set(ordenes);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  protected pedirEliminar(orden: OrdenTrabajo): void {
    this.ordenAEliminar = orden;
    this.dialogAbierto = true;
  }

  protected cancelarEliminar(): void {
    this.dialogAbierto = false;
    this.ordenAEliminar = null;
  }

  protected confirmarEliminar(): void {
    if (!this.ordenAEliminar) return;
    this.eliminando = true;
    this.ordenService.eliminar(this.ordenAEliminar.idOrdenTrabajo).subscribe({
      next: () => {
        this.toast.mostrar('Orden eliminada correctamente.', 'exito');
        this.eliminando = false;
        this.dialogAbierto = false;
        this.ordenAEliminar = null;
        this.cargar();
      },
      error: () => {
        this.eliminando = false;
      }
    });
  }
}
