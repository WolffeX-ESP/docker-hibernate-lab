-- Esquema: Gestión de proyectos y tareas
-- Relaciones: Proyecto 1:N Tarea   |   Proyecto N:M Categoria (vía proyecto_categoria)

CREATE TABLE IF NOT EXISTS proyectos (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS tareas (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    descripcion TEXT,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fecha_limite TIMESTAMP,
    proyecto_id BIGINT NOT NULL,
    CONSTRAINT fk_tarea_proyecto FOREIGN KEY (proyecto_id) REFERENCES proyectos(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS categorias (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS proyecto_categoria (
    proyecto_id BIGINT NOT NULL,
    categoria_id BIGINT NOT NULL,
    PRIMARY KEY (proyecto_id, categoria_id),
    CONSTRAINT fk_pc_proyecto FOREIGN KEY (proyecto_id) REFERENCES proyectos(id) ON DELETE CASCADE,
    CONSTRAINT fk_pc_categoria FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE CASCADE
);

-- Datos semilla
INSERT INTO proyectos (nombre, descripcion, fecha_creacion) VALUES
    ('Sistema de Gestión de Inventario', 'Control de stock y almacenes', '2024-01-10 08:00:00'),
    ('App Móvil de Delivery', 'Plataforma de entregas a domicilio', '2024-02-15 09:30:00'),
    ('Sitio Web Corporativo', 'Renovación de la web institucional', '2024-03-01 10:00:00');

INSERT INTO tareas (titulo, descripcion, estado, fecha_limite, proyecto_id) VALUES
    ('Diseño de base de datos', 'Modelado ER y scripts SQL', 'COMPLETADA', '2024-01-20 18:00:00', 1),
    ('Backend REST con Java 21', 'Endpoints con Jakarta REST y Hibernate', 'EN_PROGRESO', '2024-02-28 18:00:00', 1),
    ('Interfaz de usuario con React', 'Componentes para el dashboard', 'PENDIENTE', '2024-03-15 18:00:00', 1),
    ('Definición de la API REST', 'Documentación OpenAPI / Swagger', 'COMPLETADA', '2024-02-10 18:00:00', 2),
    ('App móvil para Android', 'Desarrollo nativo en Kotlin', 'PENDIENTE', '2024-04-01 18:00:00', 2),
    ('Diseño visual UX/UI', 'Maquetación y prototipos de pantalla', 'EN_PROGRESO', '2024-03-20 18:00:00', 3);

INSERT INTO categorias (nombre) VALUES
    ('Backend'), ('Frontend'), ('Base de Datos'), ('DevOps'), ('Móvil'), ('Diseño');

INSERT INTO proyecto_categoria (proyecto_id, categoria_id) VALUES
    (1, 1), (1, 3), (1, 4),
    (2, 1), (2, 2), (2, 5),
    (3, 2), (3, 6);
