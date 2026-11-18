import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { ToastService } from '../services/toast.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const toast = inject(ToastService);
  const auth = inject(AuthService);
  const router = inject(Router);

  return next(req).pipe(
    catchError(err => {
      const esLogin = req.url.includes('/auth/login');

      if (err.status === 401 && !esLogin) {
        auth.logout();
        router.navigate(['/login']);
        toast.mostrar('Tu sesión expiró. Inicia sesión nuevamente.', 'error');
      } else if (err.status === 403) {
        toast.mostrar('No tienes permisos para realizar esta acción.', 'error');
      } else if (err.status !== 401) {
        const mensaje = err.error?.mensaje || err.error?.error || 'Ocurrió un error inesperado.';
        toast.mostrar(mensaje, 'error');
      }

      return throwError(() => err);
    })
  );
};
