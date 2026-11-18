import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { EquipoService } from '../../../core/services/equipo.service';
import { AuthService } from '../../../core/services/auth.service';
import { Equipo } from '../../../core/models/equipo.models';
import { OrdenTrabajo } from '../../../core/models/orden.models';
import { BadgeEstado } from '../../../shared/components/badge-estado/badge-estado';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-equipo-detalle',
  standalone: true,
  imports: [CommonModule, RouterLink, BadgeEstado, Icon],
  templateUrl: './equipo-detalle.html',
  styleUrl: './equipo-detalle.scss'
})
export class EquipoDetallePage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  protected readonly router = inject(Router);
  private readonly equipoService = inject(EquipoService);
  protected readonly auth = inject(AuthService);

  readonly equipo = signal<Equipo | null>(null);
  readonly ordenes = signal<OrdenTrabajo[]>([]);
  readonly cargando = signal(true);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.equipoService.obtener(id).subscribe({
      next: (eq) => {
        this.equipo.set(eq);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
    this.equipoService.ordenes(id).subscribe(ordenes => this.ordenes.set(ordenes));
  }
}
