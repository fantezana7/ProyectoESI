CREATE TABLE IF NOT EXISTS categorias (
    id_Categorias INT NOT NULL AUTO_INCREMENT,
    nombre_categoria VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    PRIMARY KEY (id_Categorias),
    UNIQUE INDEX uk_categorias_nombre (nombre_categoria)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS jornada (
    id_jornada INT NOT NULL AUTO_INCREMENT,
    referente_jornada VARCHAR(100) NOT NULL,
    titulo_jornada VARCHAR(150) NOT NULL,
    objetivo_pedagogico VARCHAR(500) NULL DEFAULT NULL,
    categoria VARCHAR(100) NOT NULL,
    PRIMARY KEY (id_jornada)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS material (
    id_material INT NOT NULL AUTO_INCREMENT,
    titulo_material VARCHAR(150) NOT NULL,
    categoria_material INT NOT NULL,
    descripcion_material VARCHAR(500) NOT NULL,
    fuente_material VARCHAR(100) NOT NULL,
    enlace_material VARCHAR(500) NOT NULL,
    tratamiento_material VARCHAR(45) NULL DEFAULT NULL,
    procedencia_material VARCHAR(45) NULL DEFAULT NULL,
    PRIMARY KEY (id_material),
    UNIQUE INDEX uk_material_titulo (titulo_material),
    INDEX idx_material_categoria (categoria_material),
    CONSTRAINT fk_material_categoria
        FOREIGN KEY (categoria_material)
        REFERENCES categorias (id_Categorias)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS propuesta (
    id_propuesta INT NOT NULL AUTO_INCREMENT,
    origen_propuesta VARCHAR(100) NOT NULL,
    categoria INT NOT NULL,
    autor_propuesta VARCHAR(100) NULL DEFAULT NULL,
    fecha_propuesta DATE NOT NULL,
    titulo_propuesta VARCHAR(150) NOT NULL,
    descripcion_propuesta VARCHAR(500) NOT NULL,
    motivacion_propuesta VARCHAR(255) NOT NULL,
    estado_propuesta VARCHAR(45) NOT NULL DEFAULT 'Pendiente',
    motivoRechazo_propuesta VARCHAR(200) NULL DEFAULT NULL,
    PRIMARY KEY (id_propuesta),
    UNIQUE INDEX uk_propuesta_titulo (titulo_propuesta),
    INDEX idx_propuesta_categoria (categoria),
    CONSTRAINT fk_propuesta_categoria
        FOREIGN KEY (categoria)
        REFERENCES categorias (id_Categorias)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS matxpropuesta (
    id_material INT NOT NULL,
    id_propuesta INT NOT NULL,
    PRIMARY KEY (id_material, id_propuesta),
    INDEX idx_matxpropuesta_propuesta (id_propuesta),
    CONSTRAINT fk_matxpropuesta_material
        FOREIGN KEY (id_material)
        REFERENCES material (id_material)
        ON DELETE CASCADE,
    CONSTRAINT fk_matxpropuesta_propuesta
        FOREIGN KEY (id_propuesta)
        REFERENCES propuesta (id_propuesta)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS jorxmaterial (
    id_jornada INT NOT NULL,
    id_material INT NOT NULL,
    PRIMARY KEY (id_jornada, id_material),
    INDEX idx_jorxmaterial_material (id_material),
    CONSTRAINT fk_jorxmaterial_jornada
        FOREIGN KEY (id_jornada)
        REFERENCES jornada (id_jornada)
        ON DELETE CASCADE,
    CONSTRAINT fk_jorxmaterial_material
        FOREIGN KEY (id_material)
        REFERENCES material (id_material)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
