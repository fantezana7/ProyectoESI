CREATE TABLE usuarios (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    nombre_usuario VARCHAR(100) NOT NULL,
    email_usuario VARCHAR(150) NOT NULL,
    password_usuario VARCHAR(255) NOT NULL,
    rol_usuario VARCHAR(20) NOT NULL,
    PRIMARY KEY (id_usuario),
    UNIQUE INDEX uk_usuarios_email (email_usuario)
);
