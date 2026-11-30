import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { ToastService } from '../services/toast.service';

/** Muestra un aviso por cada error de la API. Si el token venció (401), cierra la sesión. */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const toast = inject(ToastService);
  const auth = inject(AuthService);

  return next(req).pipe(
    catchError(err => {
      const esLogin = req.url.includes('/auth/login');

      if (err.status === 401 && !esLogin) {
        auth.logout();
        toast.mostrar('Tu sesión expiró. Inicia sesión nuevamente.', 'error');
      } else if (err.status === 403) {
        toast.mostrar('No tienes permisos para realizar esta acción.', 'error');
      } else if (err.status === 0) {
        toast.mostrar('No se pudo conectar con el servidor. ¿Está encendido el backend?', 'error');
      } else if (err.status !== 401) {
        toast.mostrar(err.error?.mensaje || 'Ocurrió un error inesperado.', 'error');
      }
      return throwError(() => err);
    })
  );
};
