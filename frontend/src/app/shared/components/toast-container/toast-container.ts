import { Component, inject } from '@angular/core';
import { Icon } from '../../icon/icon';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  imports: [Icon],
  templateUrl: './toast-container.html',
  styleUrl: './toast-container.scss'
})
export class ToastContainerComponent {
  protected readonly toastService = inject(ToastService);
}
