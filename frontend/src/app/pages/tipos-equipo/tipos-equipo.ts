import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { TipoEquipoService } from '../../core/services/tipo-equipo.service';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';
import { TipoEquipo } from '../../core/models';
import { BadgeEstado } from '../../shared/components/badge-estado/badge-estado';
import { ConfirmDialog } from '../../shared/components/confirm-dialog/confirm-dialog';
import { EmptyState } from '../../shared/components/empty-state/empty-state';
import { Icon } from '../../shared/icon/icon';
import { Modal } from '../../shared/components/modal/modal';

@Component({
  selector: 'app-tipos-equipo',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, BadgeEstado, ConfirmDialog, EmptyState, Icon, Modal],
  templateUrl: './tipos-equipo.html'
})
export class TiposEquipoPage implements OnInit {
  private readonly tipoService = inject(TipoEquipoService);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly tipos = signal<TipoEquipo[]>([]);
  readonly cargando = signal(true);
  readonly guardando = signal(false);

  dialogForm = false;
  editando: TipoEquipo | null = null;

  dialogEliminar = false;
  eliminando = false;
  aEliminar: TipoEquipo | null = null;

  form = this.fb.group({
    nombre: ['', Validators.required],
    descripcion: ['']
  });

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    this.cargando.set(true);
    this.tipoService.listar().subscribe({
      next: (t) => {
        this.tipos.set(t);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  protected abrirNuevo(): void {
    this.editando = null;
    this.form.reset({ nombre: '', descripcion: '' });
    this.dialogForm = true;
  }

  protected abrirEditar(t: TipoEquipo): void {
    this.editando = t;
    this.form.reset({ nombre: t.nombre, descripcion: t.descripcion ?? '' });
    this.dialogForm = true;
  }

  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.guardando.set(true);
    const body = this.form.value;
    const peticion = this.editando
      ? this.tipoService.actualizar(this.editando.idTipoEquipo, body)
      : this.tipoService.crear(body);

    peticion.subscribe({
      next: () => {
        this.toast.mostrar(this.editando ? 'Tipo actualizado.' : 'Tipo creado.', 'exito');
        this.guardando.set(false);
        this.dialogForm = false;
        this.cargar();
      },
      error: () => this.guardando.set(false)
    });
  }

  protected alternar(t: TipoEquipo): void {
    this.tipoService.cambiarActivo(t.idTipoEquipo, !t.activo).subscribe({
      next: () => {
        this.toast.mostrar(t.activo ? 'Tipo desactivado.' : 'Tipo activado.', 'exito');
        this.cargar();
      }
    });
  }

  protected pedirEliminar(t: TipoEquipo): void {
    this.aEliminar = t;
    this.dialogEliminar = true;
  }

  protected confirmarEliminar(): void {
    if (!this.aEliminar) return;
    this.eliminando = true;
    this.tipoService.eliminar(this.aEliminar.idTipoEquipo).subscribe({
      next: () => {
        this.toast.mostrar('Tipo eliminado.', 'exito');
        this.eliminando = false;
        this.dialogEliminar = false;
        this.aEliminar = null;
        this.cargar();
      },
      error: () => this.eliminando = false
    });
  }
}
