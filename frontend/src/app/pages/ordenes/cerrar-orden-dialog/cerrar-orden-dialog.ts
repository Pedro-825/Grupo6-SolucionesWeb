import { Component, EventEmitter, Input, Output, OnChanges, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CerrarOrdenRequest } from '../../../core/models';
import { Icon } from '../../../shared/icon/icon';
import { Modal } from '../../../shared/components/modal/modal';

@Component({
  selector: 'app-cerrar-orden-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, Icon, Modal],
  templateUrl: './cerrar-orden-dialog.html'
})
export class CerrarOrdenDialog implements OnChanges {
  @Input() abierto = false;
  @Input() cargando = false;
  @Output() cerrar = new EventEmitter<CerrarOrdenRequest>();
  @Output() cancelar = new EventEmitter<void>();

  private readonly fb = inject(FormBuilder);

  form = this.fb.group({
    diagnostico: ['', Validators.required],
    solucion: ['', Validators.required],
    costoManoObra: [0, [Validators.required, Validators.min(0)]]
  });

  ngOnChanges(): void {
    if (this.abierto) {
      this.form.reset({ diagnostico: '', solucion: '', costoManoObra: 0 });
    }
  }

  protected confirmar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.cerrar.emit({
      diagnostico: this.form.value.diagnostico ?? '',
      solucion: this.form.value.solucion ?? '',
      costoManoObra: Number(this.form.value.costoManoObra ?? 0)
    });
  }

  protected campoInvalido(nombre: string): boolean {
    const c = this.form.get(nombre);
    return !!c && c.invalid && c.touched;
  }
}
