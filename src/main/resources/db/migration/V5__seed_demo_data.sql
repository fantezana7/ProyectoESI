-- Datos de prueba iniciales para ESI API (idempotente con INSERT IGNORE)

INSERT IGNORE INTO categorias (nombre_categoria, descripcion) VALUES
    ('Cuidado del cuerpo y la salud', 'Contenidos orientados al cuidado integral del cuerpo, la salud física y emocional.'),
    ('Afectividad', 'Vínculos saludables, empatía, respeto y expresión de emociones.'),
    ('Perspectiva de género', 'Igualdad de derechos, prevención de estereotipos y violencias por motivos de género.'),
    ('Derechos humanos', 'Reconocimiento y ejercicio de derechos en el ámbito escolar y social.');

INSERT IGNORE INTO propuesta (
    origen_propuesta, categoria, autor_propuesta, fecha_propuesta,
    titulo_propuesta, descripcion_propuesta, motivacion_propuesta,
    estado_propuesta, motivo_rechazo_propuesta
) VALUES
    (
        'Docente',
        (SELECT id_Categorias FROM categorias WHERE nombre_categoria = 'Afectividad'),
        'Laura Gómez',
        '2026-10-05',
        'Taller sobre vínculos digitales saludables',
        'Actividad grupal para reflexionar sobre el respeto y la privacidad en redes sociales.',
        'Surgió a partir de inquietudes planteadas por estudiantes de 3er año.',
        'ACEPTADA',
        NULL
    ),
    (
        'Centro de estudiantes',
        (SELECT id_Categorias FROM categorias WHERE nombre_categoria = 'Perspectiva de género'),
        'Sofía Martínez',
        '2026-10-12',
        'Cine debate sobre estereotipos en la publicidad',
        'Proyección de cortos breves seguida de una puesta en común guiada.',
        'Promover el pensamiento crítico frente a los mensajes mediáticos.',
        'PENDIENTE',
        NULL
    ),
    (
        'Familia',
        (SELECT id_Categorias FROM categorias WHERE nombre_categoria = 'Cuidado del cuerpo y la salud'),
        'Carlos Ruiz',
        '2026-09-20',
        'Charla externa sin material de referencia',
        'Propuesta general para invitar a un expositor externo.',
        'Abordar temas de salud adolescente.',
        'RECHAZADA',
        'Falta adjuntar programa y aval institucional del expositor.'
    ),
    (
        'Docente',
        (SELECT id_Categorias FROM categorias WHERE nombre_categoria = 'Derechos humanos'),
        'Martín Pereyra',
        '2026-11-01',
        'Guía de derechos y convivencia escolar',
        'Material de lectura con casos prácticos para trabajar en tutoría.',
        'Reforzar los acuerdos de convivencia en el inicio del cuatrimestre.',
        'ACEPTADA',
        NULL
    );

INSERT IGNORE INTO material (
    titulo_material, categoria_material, descripcion_material,
    fuente_material, enlace_material, tratamiento_material, procedencia_material
) VALUES
    (
        'Lineamientos curriculares para la ESI',
        (SELECT id_Categorias FROM categorias WHERE nombre_categoria = 'Derechos humanos'),
        'Documento oficial con los ejes y contenidos mínimos de Educación Sexual Integral.',
        'Ministerio de Educación',
        'https://www.argentina.gob.ar/educacion/esi',
        'Normal',
        NULL
    ),
    (
        'Guía de vínculos saludables y respeto mutuo',
        (SELECT id_Categorias FROM categorias WHERE nombre_categoria = 'Afectividad'),
        'Secuencia didáctica con dinámicas para el aula sobre comunicación y empatía.',
        'Equipo ESI Institucional',
        'https://www.argentina.gob.ar/educacion/esi/recursos',
        'Normal',
        'Propuesta'
    ),
    (
        'Prevención de estereotipos de género',
        (SELECT id_Categorias FROM categorias WHERE nombre_categoria = 'Perspectiva de género'),
        'Fichas de trabajo para analizar roles de género en la historia y la actualidad.',
        'Portal Educ.ar',
        'https://www.educ.ar',
        'Normal',
        NULL
    ),
    (
        'Salud integral en la adolescencia',
        (SELECT id_Categorias FROM categorias WHERE nombre_categoria = 'Cuidado del cuerpo y la salud'),
        'Material informativo sobre autocuidado, alimentación y bienestar emocional.',
        'Ministerio de Salud',
        'https://www.argentina.gob.ar/salud',
        'Es Prioritario',
        NULL
    );

INSERT IGNORE INTO jornada (
    referente_jornada, titulo_jornada, objetivo_pedagogico, categoria
) VALUES
    (
        'Prof. Ana Morales',
        'Jornada ESI de convivencia y afectividad',
        'Fomentar el diálogo respetuoso y el trabajo colaborativo en el aula.',
        (SELECT id_Categorias FROM categorias WHERE nombre_categoria = 'Afectividad')
    ),
    (
        'Prof. Diego Fernández',
        'Jornada ESI de derechos y ciudadanía',
        'Conocer y debatir los derechos de niñas, niños y adolescentes en la escuela.',
        (SELECT id_Categorias FROM categorias WHERE nombre_categoria = 'Derechos humanos')
    );

INSERT IGNORE INTO matxpropuesta (id_material, id_propuesta)
SELECT m.id_material, p.id_propuesta
FROM material m
JOIN propuesta p ON p.titulo_propuesta = 'Taller sobre vínculos digitales saludables'
WHERE m.titulo_material = 'Guía de vínculos saludables y respeto mutuo';

INSERT IGNORE INTO jorxmaterial (id_jornada, id_material)
SELECT j.id_jornada, m.id_material
FROM jornada j
JOIN material m ON m.titulo_material = 'Guía de vínculos saludables y respeto mutuo'
WHERE j.titulo_jornada = 'Jornada ESI de convivencia y afectividad';
