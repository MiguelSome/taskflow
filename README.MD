# TaskFlow

TaskFlow es una aplicación web de gestión empresarial orientada a portfolio profesional.  
Permite administrar usuarios, roles y tareas, con control de acceso por rol y un enfoque en buenas prácticas de backend (arquitectura por capas, validación y seguridad).

## Objetivo del proyecto

Construir una aplicación backend sólida y mantenible para gestionar el trabajo de un equipo:

- Registro y gestión de usuarios.
- Asignación y seguimiento de tareas.
- Control de permisos por rol (RBAC).
- Base preparada para un dashboard con métricas.

## Funcionalidades (estado actual)

### Implementado

- Estructura de proyecto Spring Boot (Maven) con arquitectura por capas:
  - `controller`, `service`, `repository`, `entity`, `dto`, `config`, `exception`, `security`
- Base de datos MySQL con migraciones Flyway.
- Esquema inicial (`V1`) con tablas:
  - `roles`
  - `usuarios`
  - `tareas`
- Entidades JPA y repositorios:
  - `Rol`, `Usuario`, `Tarea` (+ enums de prioridad y estado)
- Endpoint de health check:
  - `GET /api/health`
- API de roles (protegida por rol `ADMIN`):
  - `GET /api/roles`
- API de usuarios (protegida por rol `ADMIN`):
  - `GET /api/usuarios` (listar)
  - `POST /api/usuarios` (crear)
  - `PATCH /api/usuarios/{id}/desactivar` (desactivación / soft delete, conserva historial)
- Autenticación con JWT:
  - `POST /api/auth/login` (emite token JWT)
- Autorización por rol con Spring Security + filtro JWT.
- Validación de entrada con Bean Validation (`@Valid`).
- Hash de contraseñas con BCrypt.
- Manejo global de errores con respuestas HTTP claras:
  - `400` validación
  - `401` no autenticado / token inválido
  - `403` sin permisos
  - `404` recurso no encontrado
  - `409` conflicto (ej. email duplicado)
- Módulo de tareas (fase 5 completada en backend base):
  - `POST /api/tareas` (crear tarea)
  - `GET /api/tareas` (listar tareas visibles según rol)
  - `GET /api/tareas?estado=...&prioridad=...&q=...&page=0&size=10&sort=fechaCreacion,desc` (filtros opcionales + búsqueda por texto + paginación/ordenación)
  - `GET /api/tareas/{id}` (detalle de tarea con control de visibilidad)
  - `PATCH /api/tareas/{id}/estado` (cambiar estado con reglas por rol)
  - `PUT /api/tareas/{id}` (editar tarea con reglas por rol)
- Reglas de negocio aplicadas en tareas:
  - El creador de la tarea se obtiene del usuario autenticado (JWT).
  - Una tarea puede crearse sin asignar (queda en cola).
  - Solo `ADMIN` y `MANAGER` pueden crear tareas.
  - `MANAGER` solo puede asignar tareas a usuarios de su equipo.
  - `MANAGER` solo puede editar tareas que él creó.
  - `EMPLOYEE` puede cambiar el estado solo de sus tareas asignadas.
  - Pruebas manuales 5.7 validadas con usuarios `MANAGER`/`EMPLOYEE` reales (200/401/403 según caso).
  - Paginación y ordenación validadas en `GET /api/tareas` (`page`, `size`, `sort`).
  - Búsqueda por texto (`q`) en título/descripción (case-insensitive), combinable con filtros y respetando visibilidad por rol.
- Dashboard de métricas (fase 6.1 a 6.4):
  - `GET /api/dashboard/resumen` (usuario autenticado; contadores respetando visibilidad por rol)
  - Respuesta con `pending`, `inProgress`, `completed`, `total`, `low`, `medium`, `high`, `overdue`, `dueSoon`
  - Reglas de fechas: `overdue` = no completadas con `fechaLimite < ahora`; `dueSoon` = no completadas con `fechaLimite` en los próximos N días (configurable)
  - Ventana `dueSoon` configurable con `app.dashboard.due-soon-days` / `DUE_SOON_DAYS` (por defecto `7`), inyectada por constructor con `@Value`
  - Consultas `COUNT` en BD + `readOnly = true` en el servicio
  - Validado con ADMIN, MANAGER, EMPLOYEE (con equipo) y EMPLOYEE (sin equipo)
- Tests automatizados (fase 7 en progreso, JUnit 5 + Mockito):
  - `DashboardServiceTest`: resumen de dashboard para ADMIN (conteos por estado/prioridad/fechas)
  - `TareaServiceTest`: creación/asignación, cambio de estado, edición y visibilidad en listado por rol (12 tests; permisos permitidos/denegados y verificación de consultas por rol)
  - `DashboardControllerSecurityTest`: seguridad web con MockMvc (`GET /api/dashboard/resumen` devuelve 401 sin token y 200 con token válido simulado)
  - `UsuarioControllerSecurityTest`: autorización por rol con MockMvc (`GET /api/usuarios` devuelve 403 para EMPLOYEE y 200 para ADMIN)
- Documentación API con OpenAPI/Swagger (fase 8):
  - Swagger UI disponible en `/swagger-ui/index.html`
  - Especificación OpenAPI en `/v3/api-docs`
  - Configuración `bearerAuth` (JWT) con botón **Authorize** en Swagger
  - Metadatos básicos de la API (título, versión, descripción)

### En progreso / pendiente

- Ampliar cobertura de tests (casos de error/not found y más endpoints/controllers con MockMvc).
- Reglas adicionales de autorización de negocio y casos límite (si aparecen).
- Recuento de tareas asignadas por usuario y otras métricas opcionales.
- Frontend (HTML, CSS, JavaScript).

## Stack tecnológico

- **Java 21** (proyecto configurado para Java 21)
- **Spring Boot 3**
- **Spring Web**
- **Spring Data JPA / Hibernate**
- **Spring Security**
- **JWT (jjwt)**
- **Bean Validation (Jakarta Validation)**
- **MySQL** (MySQL Workbench)
- **Flyway** (migraciones SQL)
- **Maven**

## Modelo de dominio (resumen)

### Roles

- `ADMIN`: gestión total de usuarios y tareas.
- `MANAGER`: gestión y asignación de tareas dentro de su equipo.
- `EMPLOYEE`: consulta y actualización de sus tareas asignadas.

### Reglas de negocio principales

- Una tarea puede existir sin usuario asignado (queda en cola).
- Eliminar un usuario significa **desactivarlo** (`activo = false`), conservando historial.
- Un manager solo puede asignar tareas a usuarios de su equipo.
- Un manager solo puede editar tareas que él mismo creó.

## Estructura del proyecto

```text
src/
  main/
    java/com/taskflow/
      config/
      controller/
      dto/
      entity/
      exception/
      repository/
      security/
      service/
      TaskflowApplication.java
    resources/
      application.properties
      db/migration/
        V1__create_schema.sql
```

## Requisitos previos

- Java 21+
- Maven
- MySQL Server + MySQL Workbench
- Git

## Configuración local

### 1. Crear la base de datos

En MySQL Workbench, crea la base de datos:

```sql
CREATE DATABASE taskflow_db;
```

### 2. Configurar credenciales (variables de entorno)

La aplicación lee estas propiedades desde `application.properties`:

- `DB_USER` (por defecto `root`)
- `DB_PASSWORD` (por defecto vacío)
- `JWT_SECRET` (opcional en desarrollo; tiene valor por defecto)
- `JWT_EXPIRATION_MS` (opcional; por defecto `3600000`)

Ejemplo en macOS/Linux:

```bash
export DB_USER=taskflow_user
export DB_PASSWORD=taskflow_pass
```

> Recomendado: usar un usuario de base de datos dedicado para la app (no `root`).

### 3. Ejecutar la aplicación

```bash
mvn spring-boot:run
```

La API arranca en:

- `http://localhost:8080`

## Endpoints actuales

### Público

- `GET /api/health` — health check
- `POST /api/auth/login` — login y emisión de JWT
- `GET /swagger-ui/index.html` — documentación interactiva Swagger UI
- `GET /v3/api-docs` — especificación OpenAPI (JSON)

Ejemplo de login:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@taskflow.com",
    "password": "123456"
  }'
```

### Protegidos (requieren JWT)

Enviar el token en la cabecera:

```text
Authorization: Bearer <tu_token>
```

- `GET /api/roles` (ADMIN)
- `GET /api/usuarios` (ADMIN)
- `POST /api/usuarios` (ADMIN)
- `PATCH /api/usuarios/{id}/desactivar` (ADMIN; `activo=false`, sin borrado físico)
- `POST /api/tareas` (ADMIN, MANAGER)
- `GET /api/tareas` (ADMIN, MANAGER, EMPLOYEE; visibilidad según rol; filtros opcionales `estado`, `prioridad`; búsqueda por texto `q`; paginación y ordenación con `page`, `size`, `sort`)
- `GET /api/tareas/{id}` (ADMIN, MANAGER, EMPLOYEE; visibilidad según rol)
- `PATCH /api/tareas/{id}/estado` (ADMIN, MANAGER creador, EMPLOYEE asignado)
- `PUT /api/tareas/{id}` (ADMIN, MANAGER creador)
- `GET /api/dashboard/resumen` (ADMIN, MANAGER, EMPLOYEE; contadores por estado, prioridad y fechas según visibilidad)

Ejemplo de creación de usuario:

```bash
curl -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <tu_token_admin>" \
  -d '{
    "nombreCompleto": "Empleado Demo",
    "email": "empleado@taskflow.com",
    "password": "123456",
    "rolId": 3
  }'
```

Ejemplo de creación de tarea:

```bash
curl -X POST http://localhost:8080/api/tareas \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <tu_token_admin_o_manager>" \
  -d '{
    "titulo": "Primera tarea",
    "descripcion": "Tarea de prueba",
    "prioridad": "HIGH",
    "fechaLimite": null,
    "asignadoAId": null
  }'
```

## Seguridad (estado actual)

- Spring Security configurado en modo **stateless** (JWT).
- Login con validación de credenciales y contraseña cifrada con BCrypt.
- Filtro JWT para autenticar peticiones protegidas.
- Autorización por rol en endpoints (`ADMIN` en gestión de usuarios/roles).
- Respuestas de seguridad en JSON (`401` / `403`).
- Contraseñas almacenadas con **BCrypt** (nunca en texto plano).
- Validación de datos en backend.

## Próximos pasos

- Hacer commit/push de los cambios de la fase 9.1 (desactivar usuario / soft delete + README).
- Completar detalles pendientes de usuarios (edición) y añadir más mejoras de tareas (ej. tests de error/not found).
- Añadir más cobertura de tests (casos de error/not found) y/o documentación de respuestas en OpenAPI.
- Desarrollar frontend (HTML, CSS, JavaScript).

## Autor

Proyecto desarrollado por **Miguel Some** como parte de su portfolio profesional (DAM).