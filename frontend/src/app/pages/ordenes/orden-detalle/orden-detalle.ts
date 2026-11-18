import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { OrdenService } from '../../../core/services/orden.service';
import { AuthService } from '../../../core/services/auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { OrdenTrabajo, CerrarOrdenRequest } from '../../../core/models/orden.models';
import { BadgeEstado } from '../../../shared/components/badge-estado/badge-estado';
import { ConfirmDialog } from '../../../shared/components/confirm-dialog/confirm-dialog';
import { CerrarOrdenDialog } from '../cerrar-orden-dialog/cerrar-orden-dialog';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-orden-detalle',
  standalone: true,
  imports: [CommonModule, RouterLink, BadgeEstado, ConfirmDialog, CerrarOrdenDialog, Icon],
  templateUrl: './orden-detalle.html',
  styleUrl: './orden-detalle.scss'
})
export class OrdenDetallePage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  protected readonly router = inject(Router);
  private readonly ordenService = inject(OrdenService);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);

  readonly orden = signal<OrdenTrabajo | null>(null);
  readonly cargando = signal(true);
  readonly accionCargando = signal(false);

  dialogCerrar = false;
  dialogEliminar = false;

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.ordenService.obtener(id).subscribe({
      next: (o) => {
        this.orden.set(o);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  protected esAsignado(): boolean {
    const o = this.orden();
    return !!o && o.idTecnico === this.auth.usuarioActual()?.idUsuario;
  }

  protected puedeOperar(): boolean {
    return this.auth.esAdmin() || this.esAsignado();
  }

  protected iniciar(): void {
    const o = this.orden();
    if (!o) return;
    this.accionCargando.set(true);
    this.ordenService.iniciar(o.idOrdenTrabajo).subscribe({
      next: () => {
        this.toast.mostrar('Orden iniciada.', 'exito');
        this.accionCargando.set(false);
        this.cargar();
      },
      error: () => this.accionCargando.set(false)
    });
  }

  protected abrirCerrar(): void {
    this.dialogCerrar = true;
  }

  protected confirmarCerrar(request: CerrarOrdenRequest): void {
    const o = this.orden();
    if (!o) return;
    this.accionCargando.set(true);
    this.ordenService.cerrar(o.idOrdenTrabajo, request).subscribe({
      next: () => {
        this.toast.mostrar('Orden cerrada correctamente.', 'exito');
        this.accionCargando.set(false);
        this.dialogCerrar = false;
        this.cargar();
      },
      error: () => this.accionCargando.set(false)
    });
  }

  protected confirmarEliminar(): void {
    const o = this.orden();
    if (!o) return;
    this.accionCargando.set(true);
    this.ordenService.eliminar(o.idOrdenTrabajo).subscribe({
      next: () => {
        this.toast.mostrar('Orden eliminada.', 'exito');
        this.router.navigate(['/ordenes']);
      },
      error: () => this.accionCargando.set(false)
    });
  }

  protected pasoActivo(index: number): string {
    const estado = this.orden()?.estado;
    const ordenEstados = ['PENDIENTE', 'EN_PROCESO', 'CERRADA'];
    const actual = ordenEstados.indexOf(estado ?? 'PENDIENTE');
    if (index < actual) return 'completado';
    if (index === actual) return 'activo';
    return 'pendiente';
  }
}
