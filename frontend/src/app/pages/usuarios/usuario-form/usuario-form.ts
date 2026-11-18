import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { UsuarioService } from '../../../core/services/usuario.service';
import { ToastService } from '../../../core/services/toast.service';
import { ROLES, ESTADOS_USUARIO } from '../../../core/models/usuario.models';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-usuario-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, Icon],
  templateUrl: './usuario-form.html',
  styleUrl: './usuario-form.scss'
})
export class UsuarioFormPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly usuarioService = inject(UsuarioService);
  private readonly toast = inject(ToastService);

  readonly roles = ROLES;
  readonly estados = ESTADOS_USUARIO;
  readonly cargando = signal(false);

  esEdicion = false;
  idUsuario: number | null = null;

  form = this.fb.group({
    codigoUpn: ['', Validators.required],
    nombre: ['', Validators.required],
    correo: ['', [Validators.required, Validators.email]],
    password: [''],
    rol: ['TECNICO', Validators.required],
    estado: ['ACTIVO', Validators.required]
  });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.esEdicion = true;
      this.idUsuario = Number(id);
      this.usuarioService.obtener(this.idUsuario).subscribe(u => {
        this.form.patchValue({
          codigoUpn: u.codigoUpn,
          nombre: u.nombre,
          correo: u.correo,
          rol: u.rol,
          estado: u.estado
        });
      });
    }
  }

  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const body: any = {
      codigoUpn: this.form.value.codigoUpn,
      nombre: this.form.value.nombre,
      correo: this.form.value.correo,
      rol: this.form.value.rol,
      estado: this.form.value.estado
    };
    if (this.form.value.password) {
      body.password = this.form.value.password;
    }

    this.cargando.set(true);
    const peticion = this.esEdicion
      ? this.usuarioService.actualizar(this.idUsuario!, body)
      : this.usuarioService.crear(body);

    peticion.subscribe({
      next: () => {
        this.toast.mostrar(this.esEdicion ? 'Usuario actualizado.' : 'Usuario creado.', 'exito');
        this.router.navigate(['/usuarios']);
      },
      error: () => this.cargando.set(false)
    });
  }

  protected campoInvalido(nombre: string): boolean {
    const c = this.form.get(nombre);
    return !!c && c.invalid && c.touched;
  }
}
