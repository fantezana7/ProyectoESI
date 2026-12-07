ALTER TABLE jornada
    MODIFY COLUMN titulo_jornada VARCHAR(100) NOT NULL,
    MODIFY COLUMN categoria INT NOT NULL,
    ADD UNIQUE INDEX uk_jornada_titulo (titulo_jornada),
    ADD INDEX idx_jornada_categoria (categoria),
    ADD CONSTRAINT fk_jornada_categoria
        FOREIGN KEY (categoria)
        REFERENCES categorias (id_Categorias);
