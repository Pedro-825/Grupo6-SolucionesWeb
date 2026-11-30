import { Component, OnInit, inject } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { ThemeService } from '../../core/services/theme.service';
import { API_URL } from '../../core/api.config';
import { Icon } from '../../shared/icon/icon';

@Component({
  selector: 'app-ajustes',
  standalone: true,
  imports: [Icon],
  templateUrl: './ajustes.html',
  styleUrl: './ajustes.scss'
})
export class AjustesPage implements OnInit {
  protected readonly auth = inject(AuthService);
  protected readonly theme = inject(ThemeService);
  protected readonly apiUrl = API_URL;

  /** Al abrir la página se vuelven a leer los datos del usuario desde la BD. */
  ngOnInit(): void {
    this.auth.refrescarUsuario().subscribe();
  }
}
