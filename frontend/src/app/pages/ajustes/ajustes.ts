import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../core/services/auth.service';
import { ThemeService } from '../../core/services/theme.service';
import { API_URL } from '../../core/api.config';
import { Icon } from '../../shared/icon/icon';

@Component({
  selector: 'app-ajustes',
  standalone: true,
  imports: [CommonModule, Icon],
  templateUrl: './ajustes.html',
  styleUrl: './ajustes.scss'
})
export class AjustesPage {
  protected readonly auth = inject(AuthService);
  protected readonly theme = inject(ThemeService);
  protected readonly apiUrl = API_URL;

  protected get oscuro(): boolean {
    return this.theme.oscuro();
  }
}
