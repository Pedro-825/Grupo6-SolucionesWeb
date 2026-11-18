import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Icon } from '../../icon/icon';

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  imports: [Icon],
  templateUrl: './confirm-dialog.html',
  styleUrl: './confirm-dialog.scss'
})
export class ConfirmDialog {
  @Input() abierto = false;
  @Input() titulo = 'Confirmar acción';
  @Input() mensaje = '¿Estás seguro de continuar?';
  @Input() textoConfirmar = 'Confirmar';
  @Input() peligroso = false;
  @Input() cargando = false;

  @Output() confirmar = new EventEmitter<void>();
  @Output() cancelar = new EventEmitter<void>();
}
