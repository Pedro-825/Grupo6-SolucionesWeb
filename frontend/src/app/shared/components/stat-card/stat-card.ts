import { Component, Input } from '@angular/core';
import { Icon } from '../../icon/icon';

@Component({
  selector: 'app-stat-card',
  standalone: true,
  imports: [Icon],
  templateUrl: './stat-card.html',
  styleUrl: './stat-card.scss'
})
export class StatCard {
  @Input() titulo = '';
  @Input() valor: string | number = '';
  @Input() detalle = '';
  @Input() icono = 'dashboard';
  @Input() color = 'indigo';
}
