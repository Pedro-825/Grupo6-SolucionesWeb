import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login').then(m => m.LoginPage)
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/admin-layout/admin-layout').then(m => m.AdminLayout),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      {
        path: 'dashboard',
        data: { titulo: 'Dashboard' },
        loadComponent: () => import('./pages/dashboard/dashboard').then(m => m.DashboardPage)
      },
      {
        path: 'equipos',
        data: { titulo: 'Equipos' },
        loadComponent: () => import('./pages/equipos/equipo-lista/equipo-lista').then(m => m.EquipoListaPage)
      },
      {
        path: 'equipos/nuevo',
        data: { titulo: 'Nuevo equipo' },
        loadComponent: () => import('./pages/equipos/equipo-form/equipo-form').then(m => m.EquipoFormPage)
      },
      {
        path: 'equipos/:id/editar',
        data: { titulo: 'Editar equipo' },
        loadComponent: () => import('./pages/equipos/equipo-form/equipo-form').then(m => m.EquipoFormPage)
      },
      {
        path: 'equipos/:id',
        data: { titulo: 'Detalle del equipo' },
        loadComponent: () => import('./pages/equipos/equipo-detalle/equipo-detalle').then(m => m.EquipoDetallePage)
      },
      {
        path: 'ordenes',
        data: { titulo: 'Órdenes de trabajo' },
        loadComponent: () => import('./pages/ordenes/orden-lista/orden-lista').then(m => m.OrdenListaPage)
      },
      {
        path: 'ordenes/nueva',
        data: { titulo: 'Nueva orden' },
        loadComponent: () => import('./pages/ordenes/orden-form/orden-form').then(m => m.OrdenFormPage)
      },
      {
        path: 'ordenes/:id/editar',
        data: { titulo: 'Editar orden' },
        loadComponent: () => import('./pages/ordenes/orden-form/orden-form').then(m => m.OrdenFormPage)
      },
      {
        path: 'ordenes/:id',
        data: { titulo: 'Detalle de la orden' },
        loadComponent: () => import('./pages/ordenes/orden-detalle/orden-detalle').then(m => m.OrdenDetallePage)
      },
      {
        path: 'tipos-equipo',
        data: { titulo: 'Tipos de equipo' },
        loadComponent: () => import('./pages/tipos-equipo/tipos-equipo').then(m => m.TiposEquipoPage)
      },
      {
        path: 'ubicaciones',
        data: { titulo: 'Ubicaciones' },
        loadComponent: () => import('./pages/ubicaciones/ubicaciones').then(m => m.UbicacionesPage)
      },
      {
        path: 'usuarios',
        data: { titulo: 'Usuarios' },
        canActivate: [roleGuard(['ADMIN'])],
        loadComponent: () => import('./pages/usuarios/usuario-lista/usuario-lista').then(m => m.UsuarioListaPage)
      },
      {
        path: 'usuarios/nuevo',
        data: { titulo: 'Nuevo usuario' },
        canActivate: [roleGuard(['ADMIN'])],
        loadComponent: () => import('./pages/usuarios/usuario-form/usuario-form').then(m => m.UsuarioFormPage)
      },
      {
        path: 'usuarios/:id/editar',
        data: { titulo: 'Editar usuario' },
        canActivate: [roleGuard(['ADMIN'])],
        loadComponent: () => import('./pages/usuarios/usuario-form/usuario-form').then(m => m.UsuarioFormPage)
      },
      {
        path: 'ajustes',
        data: { titulo: 'Ajustes' },
        loadComponent: () => import('./pages/ajustes/ajustes').then(m => m.AjustesPage)
      }
    ]
  },
  {
    path: '**',
    loadComponent: () => import('./pages/not-found/not-found').then(m => m.NotFoundPage)
  }
];
