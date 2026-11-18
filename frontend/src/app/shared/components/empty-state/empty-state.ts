import { Component, Input } from '@angular/core';
import { Icon } from '../../icon/icon';

@Component({
  selector: 'app-empty-state',
  standalone: true,
  imports: [Icon],
  templateUrl: './empty-state.html',
  styleUrl: './empty-state.scss'
})
export class EmptyState {
  @Input() icono = 'box';
  @Input() titulo = 'No hay registros';
  @Input() descripcion = 'No se encontraron elementos para mostrar.';
}
