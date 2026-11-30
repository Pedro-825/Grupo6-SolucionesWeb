import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, ElementRef, OnDestroy, ViewChild, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import Chart from 'chart.js/auto';
import { DashboardService } from '../../core/services/dashboard.service';
import { DashboardResumen } from '../../core/models';
import { StatCard } from '../../shared/components/stat-card/stat-card';
import { BadgeEstado } from '../../shared/components/badge-estado/badge-estado';
import { EmptyState } from '../../shared/components/empty-state/empty-state';
import { Icon } from '../../shared/icon/icon';

const ETIQUETAS: Record<string, string> = {
  PENDIENTE: 'Pendiente', EN_PROCESO: 'En proceso', CERRADA: 'Cerrada',
  OPERATIVO: 'Operativo', EN_MANTENIMIENTO: 'En mantenimiento', FUERA_DE_SERVICIO: 'Fuera de servicio'
};
const COLORES: Record<string, string> = {
  PENDIENTE: '#f59e0b', EN_PROCESO: '#0ea5e9', CERRADA: '#16a34a',
  OPERATIVO: '#16a34a', EN_MANTENIMIENTO: '#f59e0b', FUERA_DE_SERVICIO: '#dc2626'
};

/** Todos los datos de esta pantalla vienen de MySQL a través de GET /api/dashboard/resumen. */
@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [DatePipe, DecimalPipe, StatCard, BadgeEstado, EmptyState, Icon],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class DashboardPage implements OnDestroy {
  @ViewChild('canvasEstados') canvasEstados?: ElementRef<HTMLCanvasElement>;

  private readonly dashboardService = inject(DashboardService);
  protected readonly router = inject(Router);

  readonly cargando = signal(true);
  readonly error = signal(false);
  readonly datos = signal<DashboardResumen | null>(null);

  protected readonly etiqueta = (estado: string) => ETIQUETAS[estado] ?? estado;
  protected readonly color = (estado: string) => COLORES[estado] ?? '#4f46e5';

  private grafico?: Chart;

  constructor() {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set(false);
    this.dashboardService.resumen().subscribe({
      next: res => {
        this.datos.set(res);
        this.cargando.set(false);
        setTimeout(() => this.dibujarGrafico(res)); // espera a que exista el <canvas>
      },
      error: () => {
        this.error.set(true);
        this.cargando.set(false);
      }
    });
  }

  /** Porcentaje de equipos en un estado (para las barras de "Equipos por estado"). */
  protected porcentaje(total: number): number {
    const equipos = this.datos()?.totalEquipos ?? 0;
    return equipos ? Math.round((total * 100) / equipos) : 0;
  }

  /** Días de atraso de una orden vencida. */
  protected diasAtraso(fechaProgramada?: string): number {
    if (!fechaProgramada) return 0;
    return Math.max(0, Math.floor((Date.now() - new Date(fechaProgramada).getTime()) / 86400000));
  }

  private dibujarGrafico(res: DashboardResumen): void {
    if (!this.canvasEstados) return;
    this.grafico?.destroy();
    this.grafico = new Chart(this.canvasEstados.nativeElement, {
      type: 'bar',
      data: {
        labels: res.ordenesPorEstado.map(e => this.etiqueta(e.estado)),
        datasets: [{
          label: 'Órdenes',
          data: res.ordenesPorEstado.map(e => e.total),
          backgroundColor: res.ordenesPorEstado.map(e => this.color(e.estado)),
          borderRadius: 8,
          maxBarThickness: 70
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
      }
    });
  }

  ngOnDestroy(): void {
    this.grafico?.destroy();
  }
}
