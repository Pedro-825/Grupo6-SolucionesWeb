import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Icon } from '../../icon/icon';

/** Ventana emergente con título y botón de cerrar. El contenido (formulario) va dentro de <app-modal>. */
@Component({
  selector: 'app-modal',
  standalone: true,
  imports: [Icon],
  template: `
    @if (abierto) {
      <div class="overlay" (click)="cerrar.emit()">
        <div class="dialogo" (click)="$event.stopPropagation()" role="dialog" aria-modal="true">
          <div class="dialogo-cabecera">
            <h3>{{ titulo }}</h3>
            <button type="button" class="btn-icono" (click)="cerrar.emit()" aria-label="Cerrar">
              <app-icon name="close" [tamanio]="16"></app-icon>
            </button>
          </div>
          <ng-content></ng-content>
        </div>
      </div>
    }
  `
})
export class Modal {
  @Input() abierto = false;
  @Input() titulo = '';
  @Output() cerrar = new EventEmitter<void>();
}
