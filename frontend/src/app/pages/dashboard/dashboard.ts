import { CommonModule } from '@angular/common';
import { Component, ElementRef, OnDestroy, ViewChild, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import Chart from 'chart.js/auto';
import { DashboardService } from '../../core/services/dashboard.service';
import { DashboardResumen } from '../../core/models/dashboard.models';
import { OrdenTrabajo } from '../../core/models/orden.models';
import { StatCard } from '../../shared/components/stat-card/stat-card';
import { BadgeEstado } from '../../shared/components/badge-estado/badge-estado';
import { Icon } from '../../shared/icon/icon';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, StatCard, BadgeEstado, Icon],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class DashboardPage implements OnDestroy {
  @ViewChild('canvasEstados') canvasEstados?: ElementRef<HTMLCanvasElement>;

  private readonly dashboardService = inject(DashboardService);
  protected readonly router = inject(Router);

  readonly cargando = signal(true);
  readonly datos = signal<DashboardResumen | null>(null);

  private grafico?: Chart;

  constructor() {
    this.cargar();
  }

  private cargar(): void {
    this.dashboardService.resumen().subscribe({
      next: (res) => {
        this.datos.set(res);
        this.cargando.set(false);
        setTimeout(() => this.renderizar(), 0);
      },
      error: () => this.cargando.set(false)
    });
  }

  protected alertas(): OrdenTrabajo[] {
    return (this.datos()?.ordenesRecientes ?? [])
      .filter(o => o.estado === 'PENDIENTE' || o.estado === 'EN_PROCESO')
      .slice(0, 5);
  }

  private renderizar(): void {
    const res = this.datos();
    if (!res || !this.canvasEstados) return;

    const etiquetas: Record<string, string> = {
      PENDIENTE: 'Pendiente',
      EN_PROCESO: 'En proceso',
      CERRADA: 'Cerrada'
    };
    const colores: Record<string, string> = {
      PENDIENTE: '#f59e0b',
      EN_PROCESO: '#0ea5e9',
      CERRADA: '#16a34a'
    };

    this.grafico?.destroy();
    this.grafico = new Chart(this.canvasEstados.nativeElement, {
      type: 'bar',
      data: {
        labels: res.ordenesPorEstado.map(e => etiquetas[e.estado] ?? e.estado),
        datasets: [{
          label: 'Órdenes',
          data: res.ordenesPorEstado.map(e => e.total),
          backgroundColor: res.ordenesPorEstado.map(e => colores[e.estado] ?? '#4f46e5'),
          borderRadius: 8,
          maxBarThickness: 70
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: {
          y: { beginAtZero: true, ticks: { precision: 0 } }
        }
      }
    });
  }

  ngOnDestroy(): void {
    this.grafico?.destroy();
  }
}
