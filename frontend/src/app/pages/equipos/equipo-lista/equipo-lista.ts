import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Subject, debounceTime } from 'rxjs';
import { EquipoService } from '../../../core/services/equipo.service';
import { TipoEquipoService } from '../../../core/services/tipo-equipo.service';
import { AuthService } from '../../../core/services/auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { Equipo } from '../../../core/models/equipo.models';
import { TipoEquipo } from '../../../core/models/catalogo.models';
import { ESTADOS_EQUIPO } from '../../../core/models/equipo.models';
import { BadgeEstado } from '../../../shared/components/badge-estado/badge-estado';
import { ConfirmDialog } from '../../../shared/components/confirm-dialog/confirm-dialog';
import { EmptyState } from '../../../shared/components/empty-state/empty-state';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-equipo-lista',
  standalone: true,
  imports: [CommonModule, RouterLink, BadgeEstado, ConfirmDialog, EmptyState, Icon],
  templateUrl: './equipo-lista.html',
  styleUrl: './equipo-lista.scss'
})
export class EquipoListaPage implements OnInit, OnDestroy {
  private readonly equipoService = inject(EquipoService);
  private readonly tipoEquipoService = inject(TipoEquipoService);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);
  protected readonly router = inject(Router);

  private readonly busqueda$ = new Subject<string>();
  private sub?: { unsubscribe(): void };

  readonly equipos = signal<Equipo[]>([]);
  readonly tipos = signal<TipoEquipo[]>([]);
  readonly cargando = signal(true);

  texto = '';
  estado = '';
  idTipo = '';

  readonly estados = ESTADOS_EQUIPO;

  dialogAbierto = false;
  eliminando = false;
  equipoAEliminar: Equipo | null = null;

  ngOnInit(): void {
    this.sub = this.busqueda$.pipe(debounceTime(300)).subscribe(() => this.cargar());
    this.tipoEquipoService.listar().subscribe(tipos => this.tipos.set(tipos));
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
    this.idTipo = '';
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.equipoService.listar({
      texto: this.texto || undefined,
      estado: this.estado || undefined,
      idTipo: this.idTipo ? Number(this.idTipo) : undefined
    }).subscribe({
      next: (equipos) => {
        this.equipos.set(equipos);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  protected pedirEliminar(equipo: Equipo): void {
    this.equipoAEliminar = equipo;
    this.dialogAbierto = true;
  }

  protected cancelarEliminar(): void {
    this.dialogAbierto = false;
    this.equipoAEliminar = null;
  }

  protected confirmarEliminar(): void {
    if (!this.equipoAEliminar) return;
    this.eliminando = true;
    this.equipoService.eliminar(this.equipoAEliminar.idEquipo).subscribe({
      next: () => {
        this.toast.mostrar('Equipo eliminado correctamente.', 'exito');
        this.eliminando = false;
        this.dialogAbierto = false;
        this.equipoAEliminar = null;
        this.cargar();
      },
      error: () => {
        this.eliminando = false;
      }
    });
  }
}
