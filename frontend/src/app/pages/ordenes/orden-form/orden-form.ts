import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { OrdenService } from '../../../core/services/orden.service';
import { EquipoService } from '../../../core/services/equipo.service';
import { UsuarioService } from '../../../core/services/usuario.service';
import { ToastService } from '../../../core/services/toast.service';
import { Equipo } from '../../../core/models/equipo.models';
import { Usuario } from '../../../core/models/usuario.models';
import { TIPOS_ORDEN, PRIORIDADES } from '../../../core/models/orden.models';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-orden-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, Icon],
  templateUrl: './orden-form.html',
  styleUrl: './orden-form.scss'
})
export class OrdenFormPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly ordenService = inject(OrdenService);
  private readonly equipoService = inject(EquipoService);
  private readonly usuarioService = inject(UsuarioService);
  private readonly toast = inject(ToastService);

  readonly equipos = signal<Equipo[]>([]);
  readonly tecnicos = signal<Usuario[]>([]);
  readonly tipos = TIPOS_ORDEN;
  readonly prioridades = PRIORIDADES;
  readonly cargando = signal(false);

  esEdicion = false;
  idOrden: number | null = null;

  form = this.fb.group({
    idEquipo: [null as number | null, Validators.required],
    tipo: ['CORRECTIVO', Validators.required],
    prioridad: ['MEDIA', Validators.required],
    descripcion: ['', Validators.required],
    fechaProgramada: [''],
    idTecnico: [null as number | null],
    observacion: ['']
  });

  ngOnInit(): void {
    this.equipoService.listar().subscribe(e => this.equipos.set(e));
    this.usuarioService.tecnicosActivos().subscribe(t => this.tecnicos.set(t));

    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.esEdicion = true;
      this.idOrden = Number(id);
      this.ordenService.obtener(this.idOrden).subscribe(o => {
        this.form.patchValue({
          idEquipo: o.idEquipo,
          tipo: o.tipo,
          prioridad: o.prioridad,
          descripcion: o.descripcion,
          fechaProgramada: o.fechaProgramada?.slice(0, 10) ?? '',
          idTecnico: o.idTecnico ?? null,
          observacion: o.observacion ?? ''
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
      fechaProgramada: this.form.value.fechaProgramada || null
    };

    this.cargando.set(true);
    const peticion = this.esEdicion
      ? this.ordenService.actualizar(this.idOrden!, body)
      : this.ordenService.crear(body);

    peticion.subscribe({
      next: () => {
        this.toast.mostrar(this.esEdicion ? 'Orden actualizada.' : 'Orden creada.', 'exito');
        this.router.navigate(['/ordenes']);
      },
      error: () => this.cargando.set(false)
    });
  }

  protected campoInvalido(nombre: string): boolean {
    const c = this.form.get(nombre);
    return !!c && c.invalid && c.touched;
  }
}
