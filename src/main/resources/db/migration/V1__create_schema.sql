CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE,
    descripcion VARCHAR(255) NULL
) ENGINE=InnoDB;

CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    rol_id BIGINT NOT NULL,
    manager_id BIGINT NULL,
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (rol_id) REFERENCES roles (id),
    CONSTRAINT fk_usuarios_manager FOREIGN KEY (manager_id) REFERENCES usuarios (id),
    CONSTRAINT chk_usuarios_email_no_vacio CHECK (email <> '')
) ENGINE=InnoDB;

CREATE TABLE tareas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    descripcion TEXT NOT NULL,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_limite DATETIME(6) NULL,
    prioridad ENUM('LOW', 'MEDIUM', 'HIGH') NOT NULL,
    estado ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
    creador_id BIGINT NOT NULL,
    asignado_a_id BIGINT NULL,
    CONSTRAINT fk_tareas_creador FOREIGN KEY (creador_id) REFERENCES usuarios (id),
    CONSTRAINT fk_tareas_asignado FOREIGN KEY (asignado_a_id) REFERENCES usuarios (id),
    CONSTRAINT chk_tareas_titulo_no_vacio CHECK (titulo <> ''),
    CONSTRAINT chk_tareas_descripcion_no_vacia CHECK (descripcion <> '')
) ENGINE=InnoDB;

CREATE INDEX idx_usuarios_rol ON usuarios (rol_id);
CREATE INDEX idx_usuarios_manager ON usuarios (manager_id);
CREATE INDEX idx_tareas_creador ON tareas (creador_id);
CREATE INDEX idx_tareas_asignado ON tareas (asignado_a_id);
CREATE INDEX idx_tareas_estado ON tareas (estado);
CREATE INDEX idx_tareas_prioridad ON tareas (prioridad);
CREATE INDEX idx_tareas_fecha_limite ON tareas (fecha_limite);

INSERT INTO roles (nombre, descripcion) VALUES
    ('ADMIN', 'Acceso total al sistema'),
    ('MANAGER', 'Gestiona tareas y usuarios de su equipo'),
    ('EMPLOYEE', 'Consulta y actualiza sus tareas asignadas');
