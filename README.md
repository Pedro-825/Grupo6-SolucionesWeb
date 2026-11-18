# MantenIA

Sistema web de gestión de mantenimiento de equipos e infraestructura (tipo CMMS)
para una universidad, clínica, fábrica o municipalidad. Alineado al **ODS 9:
Industria, innovación e infraestructura**.

Proyecto final del curso **Soluciones Web y Aplicaciones Distribuidas (SIST1402A)** — UPN.

## Versión actual

Este repositorio contiene la **versión base (simple)**:
login con JWT, catálogo de equipos, órdenes de trabajo, técnicos y dashboard.

La **versión compleja** (planes preventivos, repuestos, cierre transaccional con
rollback, paginación, Swagger, servicio externo de feriados, roles y despliegue)
se agrega ejecutando `promptcomplejo.txt`.

## Stack

- **Base de datos:** MySQL 8 (Workbench)
- **Backend:** Spring Boot 3.3.5, Java 21, Spring Data JPA, Spring Security + JWT (empaquetado `.war`)
- **Frontend:** Angular 21 (standalone, SCSS, Chart.js)

## Estructura

```
SolucionesWeb/
  backend/    Spring Boot (Controlador, DTO, Entidad, Repositorio, Security, Servicio)
  frontend/   Angular (core, layout, shared, pages)
  BDS.txt     Scripts SQL (Parte 1 simple / Parte 2 compleja)
  Ejecucion.txt   Instrucciones de ejecución sin administrador
```

## Credenciales de prueba

| Rol | Correo | Contraseña |
|-----|--------|------------|
| ADMIN | patricia.uceda@mantenia.pe | Admin123* |
| ADMIN | carlos.ramirez@mantenia.pe | Super123* |
| TÉCNICO | luis.mora@mantenia.pe | Tecnico123* |
| TÉCNICO | ana.torres@mantenia.pe | Tecnico123* |
| TÉCNICO | jorge.salas@mantenia.pe | Tecnico123* |
| INACTIVO | rosa.flores@mantenia.pe | Tecnico123* |

## Ejecución rápida

1. Ejecutar la **PARTE 1** de `BDS.txt` en MySQL Workbench (crea `bdbmantenia`).
2. Backend:
   ```
   cd backend
   .\mvnw.cmd spring-boot:run
   ```
3. Frontend:
   ```
   cd frontend
   npm ci
   npm start
   ```
4. Abrir http://localhost:4200

Ver `Ejecucion.txt` para detalles de instalación portable, despliegue en Tomcat,
SSL y solución de errores.

## Endpoints principales (todos bajo `/api`)

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | /auth/login | Iniciar sesión (devuelve JWT) |
| GET | /auth/me | Usuario autenticado |
| GET/POST/PUT/DELETE | /equipos | CRUD de equipos |
| GET | /equipos/{id}/ordenes | Historial de órdenes del equipo |
| GET/POST/PUT/DELETE | /ordenes | CRUD de órdenes |
| PATCH | /ordenes/{id}/iniciar | Iniciar orden |
| PATCH | /ordenes/{id}/cerrar | Cerrar orden (diagnóstico, solución, costo) |
| GET | /ordenes/mias | Órdenes del técnico actual |
| GET/POST/PUT/PATCH/DELETE | /tipos-equipo | Catálogo de tipos |
| GET/POST/PUT/PATCH/DELETE | /ubicaciones | Catálogo de ubicaciones |
| GET/POST/PUT/PATCH | /usuarios | Gestión de usuarios (ADMIN) |
| GET | /dashboard/resumen | Resumen del dashboard |

## Nota de seguridad

Las contraseñas se guardan con BCrypt y la sesión usa tokens JWT con expiración.
El secreto JWT del proyecto es de demostración; en producción debe ir en una
variable de entorno.
