import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { EquipoService } from '../../../core/services/equipo.service';
import { TipoEquipoService } from '../../../core/services/tipo-equipo.service';
import { UbicacionService } from '../../../core/services/ubicacion.service';
import { ToastService } from '../../../core/services/toast.service';
import { TipoEquipo, Ubicacion } from '../../../core/models/catalogo.models';
import { ESTADOS_EQUIPO } from '../../../core/models/equipo.models';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-equipo-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, Icon],
  templateUrl: './equipo-form.html',
  styleUrl: './equipo-form.scss'
})
export class EquipoFormPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly equipoService = inject(EquipoService);
  private readonly tipoEquipoService = inject(TipoEquipoService);
  private readonly ubicacionService = inject(UbicacionService);
  private readonly toast = inject(ToastService);

  readonly tipos = signal<TipoEquipo[]>([]);
  readonly ubicaciones = signal<Ubicacion[]>([]);
  readonly estados = ESTADOS_EQUIPO;
  readonly cargando = signal(false);

  esEdicion = false;
  idEquipo: number | null = null;

  form = this.fb.group({
    codigo: ['', [Validators.required]],
    nombre: ['', Validators.required],
    marca: [''],
    modelo: [''],
    serie: [''],
    fechaAdquisicion: [''],
    fechaUltimoMantenimiento: [''],
    estado: ['OPERATIVO', Validators.required],
    idTipoEquipo: [null as number | null, Validators.required],
    idUbicacion: [null as number | null, Validators.required]
  });

  ngOnInit(): void {
    this.tipoEquipoService.listar().subscribe(t => this.tipos.set(t));
    this.ubicacionService.listar().subscribe(u => this.ubicaciones.set(u));

    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.esEdicion = true;
      this.idEquipo = Number(id);
      this.equipoService.obtener(this.idEquipo).subscribe(eq => {
        this.form.patchValue({
          codigo: eq.codigo,
          nombre: eq.nombre,
          marca: eq.marca ?? '',
          modelo: eq.modelo ?? '',
          serie: eq.serie ?? '',
          fechaAdquisicion: eq.fechaAdquisicion?.slice(0, 10) ?? '',
          fechaUltimoMantenimiento: eq.fechaUltimoMantenimiento?.slice(0, 10) ?? '',
          estado: eq.estado,
          idTipoEquipo: eq.idTipoEquipo,
          idUbicacion: eq.idUbicacion
        });
      });
    }
  }

  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const body = {
      ...this.form.value,
      fechaAdquisicion: this.form.value.fechaAdquisicion || null,
      fechaUltimoMantenimiento: this.form.value.fechaUltimoMantenimiento || null
    };

    this.cargando.set(true);
    const peticion = this.esEdicion
      ? this.equipoService.actualizar(this.idEquipo!, body)
      : this.equipoService.crear(body);

    peticion.subscribe({
      next: () => {
        this.toast.mostrar(this.esEdicion ? 'Equipo actualizado.' : 'Equipo creado.', 'exito');
        this.router.navigate(['/equipos']);
      },
      error: () => this.cargando.set(false)
    });
  }

  protected campoInvalido(nombre: string): boolean {
    const c = this.form.get(nombre);
    return !!c && c.invalid && c.touched;
  }
}
