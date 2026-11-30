import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { UbicacionService } from '../../core/services/ubicacion.service';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';
import { Ubicacion } from '../../core/models';
import { BadgeEstado } from '../../shared/components/badge-estado/badge-estado';
import { ConfirmDialog } from '../../shared/components/confirm-dialog/confirm-dialog';
import { EmptyState } from '../../shared/components/empty-state/empty-state';
import { Icon } from '../../shared/icon/icon';
import { Modal } from '../../shared/components/modal/modal';

@Component({
  selector: 'app-ubicaciones',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, BadgeEstado, ConfirmDialog, EmptyState, Icon, Modal],
  templateUrl: './ubicaciones.html'
})
export class UbicacionesPage implements OnInit {
  private readonly ubicacionService = inject(UbicacionService);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly ubicaciones = signal<Ubicacion[]>([]);
  readonly cargando = signal(true);
  readonly guardando = signal(false);

  dialogForm = false;
  editando: Ubicacion | null = null;

  dialogEliminar = false;
  eliminando = false;
  aEliminar: Ubicacion | null = null;

  form = this.fb.group({
    nombre: ['', Validators.required],
    sede: ['', Validators.required],
    piso: ['', Validators.required],
    referencia: ['']
  });

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    this.cargando.set(true);
    this.ubicacionService.listar().subscribe({
      next: (u) => {
        this.ubicaciones.set(u);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  protected abrirNuevo(): void {
    this.editando = null;
    this.form.reset({ nombre: '', sede: '', piso: '', referencia: '' });
    this.dialogForm = true;
  }

  protected abrirEditar(u: Ubicacion): void {
    this.editando = u;
    this.form.reset({ nombre: u.nombre, sede: u.sede, piso: u.piso, referencia: u.referencia ?? '' });
    this.dialogForm = true;
  }

  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.guardando.set(true);
    const peticion = this.editando
      ? this.ubicacionService.actualizar(this.editando.idUbicacion, this.form.value)
      : this.ubicacionService.crear(this.form.value);

    peticion.subscribe({
      next: () => {
        this.toast.mostrar(this.editando ? 'Ubicación actualizada.' : 'Ubicación creada.', 'exito');
        this.guardando.set(false);
        this.dialogForm = false;
        this.cargar();
      },
      error: () => this.guardando.set(false)
    });
  }

  protected alternar(u: Ubicacion): void {
    this.ubicacionService.cambiarActivo(u.idUbicacion, !u.activo).subscribe({
      next: () => {
        this.toast.mostrar(u.activo ? 'Ubicación desactivada.' : 'Ubicación activada.', 'exito');
        this.cargar();
      }
    });
  }

  protected pedirEliminar(u: Ubicacion): void {
    this.aEliminar = u;
    this.dialogEliminar = true;
  }

  protected confirmarEliminar(): void {
    if (!this.aEliminar) return;
    this.eliminando = true;
    this.ubicacionService.eliminar(this.aEliminar.idUbicacion).subscribe({
      next: () => {
        this.toast.mostrar('Ubicación eliminada.', 'exito');
        this.eliminando = false;
        this.dialogEliminar = false;
        this.aEliminar = null;
        this.cargar();
      },
      error: () => this.eliminando = false
    });
  }
}
