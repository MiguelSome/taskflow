# TASKFLOW — ESPECIFICACIÓN FUNCIONAL (spec.md)

## 1. VISIÓN GENERAL DEL SISTEMA

TaskFlow es una aplicación web de gestión empresarial orientada a portfolio profesional. Permite la administración centralizada de usuarios, asignación y seguimiento de tareas por roles, así como la visualización de métricas clave en un dashboard dinámico.

## 2. REQUISITOS FUNCIONALES

### 2.1 Gestión de Usuarios

- **Registro e inicio de sesión:** Autenticación segura.
- **Gestión de perfil:** Crear, consultar, modificar y desactivar/eliminar usuarios.
- **Validaciones:** Evitar correos duplicados y garantizar contraseñas seguras.

### 2.2 Roles y Permisos (RBAC)

- **ADMIN:** Gestión total de usuarios, asignación global de tareas y control de roles/permisos.
- **MANAGER:** Gestión y asignación de tareas a su equipo, supervisión del progreso de proyectos.
- **EMPLOYEE:** Consulta y actualización del estado de sus propias tareas asignadas.
- *Nota:* La autorización debe validarse estrictamente en el backend.

### 2.3 Gestión de Tareas

- **Atributos:** ID, Título, Descripción, Usuario Creador, Usuario Asignado, Fecha Creación, Fecha Límite, Prioridad y Estado.
- **Estados:** `PENDING`, `IN_PROGRESS`, `COMPLETED`.
- **Prioridades:** `LOW`, `MEDIUM`, `HIGH`.
- **Operaciones:** Filtros, búsqueda, ordenación y paginación.

### 2.4 Dashboard y Métricas

- Visualización de totales de tareas por estado (`PENDING`, `IN_PROGRESS`, `COMPLETED`).
- Recuento de tareas asignadas por usuario.

## 3. REQUISITOS NO FUNCIONALES Y ARQUITECTURA

### 3.1 Arquitectura Backend

- **Patrón:** Arquitectura por capas (Separación de Responsabilidades / SOLID).
- **Capas:** Controller, Service, Repository, Entity, DTO, Config, Exception, Security.

### 3.2 Seguridad

- **Spring Security:** Autenticación mediante JWT o Sesiones.
- **Cifrado:** Hashing de contraseñas obligatoriamente con BCrypt.
- **Protección:** Validación de entradas (DTOs), control de CORS/CSRF y gestión centralizada de excepciones.

### 3.3 Stack y Migraciones

- **Backend:** Java LTS, Spring Boot, Spring Data JPA, Hibernate, Maven.
- **Base de Datos y GUI:** MySQL (MySQL Server) administrado con **MySQL Workbench** para modelado visual E-R y gestión de esquemas. Conector `mysql-connector-j` en Spring Boot.
- **Control de Versiones de BD:** Migraciones de esquema gestionadas con Flyway adaptado a sintaxis MySQL.
- **Frontend:** HTML5, CSS3, JavaScript ES6 (sin frameworks pesados).