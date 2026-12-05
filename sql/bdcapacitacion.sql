-- =====================================================================
-- Práctica integradora: Gestión de cursos y matrículas
-- Base de datos: bdcapacitacion  |  Schema: academico  |  PostgreSQL
-- =====================================================================
-- CÓMO EJECUTARLO (pgAdmin)
--   Bloque 1: conectado a "postgres", quitar el comentario y ejecutar SOLO el CREATE DATABASE.
--   Bloque 2: Query Tool sobre "bdcapacitacion"; ejecutar de una vez.
--   Bloque 3: quitar el comentario y ejecutar UNA POR UNA (todas deben fallar).
-- =====================================================================

-- BLOQUE 1 -------------------------------------------------------------
-- CREATE DATABASE bdcapacitacion;

-- BLOQUE 2 -------------------------------------------------------------
DROP SCHEMA IF EXISTS academico CASCADE;
CREATE SCHEMA academico;

CREATE TABLE academico.cursos (
    id_curso        INTEGER GENERATED ALWAYS AS IDENTITY,
    codigo          VARCHAR(15)   NOT NULL,
    nombre          VARCHAR(100)  NOT NULL,
    duracion_horas  INTEGER       NOT NULL,
    precio          NUMERIC(10,2) NOT NULL,
    CONSTRAINT pk_cursos PRIMARY KEY (id_curso),
    CONSTRAINT uq_cursos_codigo UNIQUE (codigo),
    CONSTRAINT ck_cursos_duracion CHECK (duracion_horas > 0),
    CONSTRAINT ck_cursos_precio   CHECK (precio >= 0)
);

CREATE TABLE academico.matriculas (
    id_matricula     INTEGER GENERATED ALWAYS AS IDENTITY,
    id_curso         INTEGER       NOT NULL,
    participante     VARCHAR(100)  NOT NULL,
    correo           VARCHAR(120)  NOT NULL,
    fecha_matricula  DATE          NOT NULL DEFAULT CURRENT_DATE,
    monto_pagado     NUMERIC(10,2) NOT NULL,
    estado           VARCHAR(20)   NOT NULL,
    CONSTRAINT pk_matriculas PRIMARY KEY (id_matricula),
    CONSTRAINT fk_matriculas_curso FOREIGN KEY (id_curso)
        REFERENCES academico.cursos (id_curso)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_matriculas_monto  CHECK (monto_pagado >= 0),
    CONSTRAINT ck_matriculas_estado CHECK (estado IN ('Activa', 'Finalizada', 'Cancelada'))
);

CREATE INDEX idx_matriculas_id_curso ON academico.matriculas (id_curso);

INSERT INTO academico.cursos (codigo, nombre, duracion_horas, precio) VALUES
('CUR-001', 'Programación en Java',            40, 150.00),
('CUR-002', 'Bases de Datos con PostgreSQL',   32, 120.00),
('CUR-003', 'Diseño Web con HTML y CSS',       24,  90.00),
('CUR-004', 'Excel Avanzado',                  16,  60.00),
('CUR-005', 'Redes y Seguridad Informática',   48, 200.00),
('CUR-006', 'Gestión de Proyectos Ágiles',     20,  80.00);   -- sin matrículas

INSERT INTO academico.matriculas (id_curso, participante, correo, fecha_matricula, monto_pagado, estado) VALUES
(1, 'Andrea Morales',  'amorales@correo.com',  '2026-09-03', 150.00, 'Finalizada'),
(1, 'Kevin Rodríguez', 'krodriguez@correo.com','2026-09-10', 150.00, 'Activa'),
(1, 'Paola Herrera',   'pherrera@correo.com',  '2026-10-05',  75.00, 'Activa'),
(1, 'Diego Sánchez',   'dsanchez@correo.com',  '2026-11-12',   0.00, 'Cancelada'),
(2, 'Valeria Castro',  'vcastro@correo.com',   '2026-09-15', 120.00, 'Finalizada'),
(2, 'Luis Mendoza',    'lmendoza@correo.com',  '2026-10-01', 120.00, 'Activa'),
(2, 'Fernanda Ríos',   'frios@correo.com',     '2026-10-20',  60.00, 'Activa'),
(2, 'Andrea Morales',  'amorales@correo.com',  '2026-11-18', 120.00, 'Activa'),
(3, 'Gabriel Torres',  'gtorres@correo.com',   '2026-09-08',  90.00, 'Finalizada'),
(3, 'Camila Vargas',   'cvargas@correo.com',   '2026-10-14',  45.00, 'Cancelada'),
(3, 'Ricardo López',   'rlopez@correo.com',    '2026-11-25',  90.00, 'Activa'),
(4, 'Sofía Jarquín',   'sjarquin@correo.com',  '2026-09-20',  60.00, 'Finalizada'),
(4, 'Mateo Guevara',   'mguevara@correo.com',  '2026-10-28',  60.00, 'Finalizada'),
(4, 'Daniela Cruz',    'dcruz@correo.com',     DEFAULT,       30.00, 'Activa'),   -- prueba el DEFAULT
(5, 'Jorge Espinoza',  'jespinoza@correo.com', '2026-10-09', 200.00, 'Activa'),
(5, 'Natalia Pérez',   'nperez@correo.com',    '2026-11-30', 100.00, 'Activa');

-- Verificación (esperado: 16 matrículas, 1470.00; CUR-006 con 0)
SELECT current_database();

SELECT c.codigo, c.nombre, COUNT(m.id_matricula) AS matriculas,
       COALESCE(SUM(m.monto_pagado), 0) AS total_pagado
FROM academico.cursos c
LEFT JOIN academico.matriculas m ON m.id_curso = c.id_curso
GROUP BY c.id_curso, c.codigo, c.nombre
ORDER BY c.codigo;

-- BLOQUE 3: pruebas de restricciones (UNA POR UNA; todas fallan) --------
-- INSERT INTO academico.cursos (codigo, nombre, duracion_horas, precio) VALUES ('CUR-099', 'Prueba', 0, 50.00);      -- ck_cursos_duracion
-- INSERT INTO academico.cursos (codigo, nombre, duracion_horas, precio) VALUES ('CUR-099', 'Prueba', 10, -5.00);     -- ck_cursos_precio
-- INSERT INTO academico.cursos (codigo, nombre, duracion_horas, precio) VALUES ('CUR-001', 'Duplicado', 10, 50.00);  -- uq_cursos_codigo
-- INSERT INTO academico.matriculas (id_curso, participante, correo, monto_pagado, estado) VALUES (1, 'Prueba', 'p@correo.com', -10.00, 'Activa');     -- ck_matriculas_monto
-- INSERT INTO academico.matriculas (id_curso, participante, correo, monto_pagado, estado) VALUES (1, 'Prueba', 'p@correo.com', 10.00, 'Pendiente');  -- ck_matriculas_estado
-- INSERT INTO academico.matriculas (id_curso, participante, correo, monto_pagado, estado) VALUES (999, 'Prueba', 'p@correo.com', 10.00, 'Activa');   -- fk_matriculas_curso
-- DELETE FROM academico.cursos WHERE id_curso = 1;   -- fk_matriculas_curso (RESTRICT)
