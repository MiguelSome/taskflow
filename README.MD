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
- API de roles:
  - `GET /api/roles`
- API de usuarios:
  - `GET /api/usuarios` (listar)
  - `POST /api/usuarios` (crear)
- Validación de entrada con Bean Validation (`@Valid`).
- Hash de contraseñas con BCrypt.
- Manejo global de errores con respuestas HTTP claras:
  - `400` validación
  - `404` recurso no encontrado
  - `409` conflicto (ej. email duplicado)

### En progreso / pendiente

- Autenticación con JWT (login y emisión de token).
- Autorización por rol en endpoints (ADMIN / MANAGER / EMPLOYEE).
- Gestión completa de tareas (CRUD, filtros, paginación, reglas por rol).
- Dashboard de métricas.
- Frontend (HTML, CSS, JavaScript).

## Stack tecnológico

- **Java 21** (proyecto configurado para Java 21)
- **Spring Boot 3**
- **Spring Web**
- **Spring Data JPA / Hibernate**
- **Spring Security** (configuración inicial)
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

### Health

- `GET /api/health`
- Respuesta esperada:

```json
{"status":"OK"}
```

### Roles

- `GET /api/roles`

### Usuarios

- `GET /api/usuarios`
- `POST /api/usuarios`

Ejemplo de creación de usuario:

```bash
curl -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{
    "nombreCompleto": "Admin Demo",
    "email": "admin@taskflow.com",
    "password": "123456",
    "rolId": 1
  }'
```

## Seguridad (estado actual)

- Spring Security configurado con reglas iniciales.
- Endpoint público temporalmente para desarrollo:
  - `/api/health`
  - `/api/roles`
  - `/api/usuarios/**` (temporal, se protegerá con JWT)
- Contraseñas almacenadas con **BCrypt** (nunca en texto plano).
- Validación de datos en backend.

## Próximos pasos

- Implementar login con JWT.
- Proteger endpoints por rol.
- Añadir módulo de tareas (CRUD + reglas de negocio).
- Añadir métricas de dashboard.
- Añadir tests (JUnit/Mockito) y documentación API (OpenAPI/Swagger).

## Autor

Proyecto desarrollado por **Miguel Some** como parte de su portfolio profesional (DAM).