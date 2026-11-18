import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-badge-estado',
  standalone: true,
  templateUrl: './badge-estado.html',
  styleUrl: './badge-estado.scss'
})
export class BadgeEstado {
  @Input() estado = '';

  get clase(): string {
    const mapa: Record<string, string> = {
      OPERATIVO: 'badge-verde',
      EN_MANTENIMIENTO: 'badge-ambar',
      FUERA_DE_SERVICIO: 'badge-rojo',
      PENDIENTE: 'badge-ambar',
      EN_PROCESO: 'badge-azul',
      CERRADA: 'badge-verde',
      CANCELADA: 'badge-gris',
      ACTIVO: 'badge-verde',
      INACTIVO: 'badge-gris',
      ALTA: 'badge-rojo',
      MEDIA: 'badge-ambar',
      BAJA: 'badge-gris',
      PREVENTIVO: 'badge-indigo',
      CORRECTIVO: 'badge-rojo',
      ADMIN: 'badge-indigo',
      TECNICO: 'badge-azul',
      SUPERVISOR: 'badge-verde'
    };
    return mapa[this.estado] ?? 'badge-gris';
  }

  get etiqueta(): string {
    const mapa: Record<string, string> = {
      OPERATIVO: 'Operativo',
      EN_MANTENIMIENTO: 'En mantenimiento',
      FUERA_DE_SERVICIO: 'Fuera de servicio',
      PENDIENTE: 'Pendiente',
      EN_PROCESO: 'En proceso',
      CERRADA: 'Cerrada',
      CANCELADA: 'Cancelada',
      ACTIVO: 'Activo',
      INACTIVO: 'Inactivo',
      ALTA: 'Alta',
      MEDIA: 'Media',
      BAJA: 'Baja',
      PREVENTIVO: 'Preventivo',
      CORRECTIVO: 'Correctivo',
      ADMIN: 'Administrador',
      TECNICO: 'Técnico',
      SUPERVISOR: 'Supervisor'
    };
    return mapa[this.estado] ?? this.estado;
  }
}
