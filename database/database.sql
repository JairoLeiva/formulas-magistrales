-- este archivo crea la base de datos, las tablas y datos de prueba para la exposicion.
-- ============================================================
-- BASE DE DATOS: farmacia_magistral
-- Sistema de Formulas Magistrales Dermatologicas
-- Avance 2 - Curso Desarrollo Web Integrado / Curso Integrador I
-- ============================================================

-- ============================================================
-- IMPORTANTE: si ya tienes la base de datos creada de una version anterior
-- y NO quieres perder tus datos, NO ejecutes este archivo completo.
-- En su lugar, corre estas lineas sobre tu base ya existente (las que ya
-- tengas aplicadas simplemente daran error de "columna/tabla ya existe",
-- eso es normal, solo sigue con la siguiente):
--
--   ALTER TABLE formulas ADD COLUMN fecha_entrega DATE NULL;
--   ALTER TABLE formulas ADD COLUMN stock_descontado BOOLEAN DEFAULT FALSE;
--
-- Y crea la tabla nueva de bitacora (registro de actividad):
--
--   CREATE TABLE bitacora (
--       id INT AUTO_INCREMENT PRIMARY KEY,
--       fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
--       usuario VARCHAR(100),
--       accion VARCHAR(50),
--       descripcion TEXT
--   );
--
-- Eso agrega lo nuevo sin borrar nada de lo que ya tienes.
-- Si prefieres empezar de cero (se pierden todos los datos actuales),
-- ejecuta todo este script normalmente (ya incluye todo lo anterior).
-- ============================================================

DROP DATABASE IF EXISTS farmacia_magistral;
CREATE DATABASE farmacia_magistral CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE farmacia_magistral;

-- ============================================================
-- TABLAS
-- ============================================================

CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    rol VARCHAR(20) DEFAULT 'farmaceutico'
);

CREATE TABLE pacientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(8) NOT NULL UNIQUE,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    edad INT,
    telefono VARCHAR(20),
    tipo_piel VARCHAR(20),
    alergias TEXT
);

CREATE TABLE insumos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    stock_gramos DECIMAL(10,2) DEFAULT 0,
    unidad VARCHAR(10) DEFAULT 'g'
);

CREATE TABLE formulas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    indicaciones TEXT,
    id_paciente INT NOT NULL,
    id_usuario_creador INT NOT NULL,
    estado VARCHAR(20) DEFAULT 'en_proceso',
    progreso INT DEFAULT 10,
    stock_descontado BOOLEAN DEFAULT FALSE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- fecha estimada en la que se debe entregar la formula al paciente (opcional).
    -- junto con fecha_creacion (orden de llegada) permite saber a quien atender primero.
    fecha_entrega DATE NULL,
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id),
    FOREIGN KEY (id_usuario_creador) REFERENCES usuarios(id)
);

CREATE TABLE formula_detalle (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_formula INT NOT NULL,
    id_insumo INT NOT NULL,
    cantidad DECIMAL(10,2) NOT NULL,
    unidad VARCHAR(10) DEFAULT 'g',
    notas TEXT,
    FOREIGN KEY (id_formula) REFERENCES formulas(id) ON DELETE CASCADE,
    FOREIGN KEY (id_insumo) REFERENCES insumos(id)
);

-- bitacora: registro de actividad (quien hizo que y cuando). se llena sola
-- desde la aplicacion cada vez que se crea una formula, se cambia su estado
-- o se elimina; no requiere que el usuario escriba nada.
CREATE TABLE bitacora (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    usuario VARCHAR(100),
    accion VARCHAR(50),
    descripcion TEXT
);

-- ============================================================
-- DATOS SEMBRADOS
-- ============================================================

-- Usuario unico del sistema
INSERT INTO usuarios (username, password, nombre_completo, rol) VALUES
('jairo', 'jairo123', 'Jairo', 'admin');

-- Pacientes
INSERT INTO pacientes (dni, nombres, apellidos, edad, telefono, tipo_piel, alergias) VALUES
('70123456', 'Ana Lucia', 'Torres Mendoza', 28, '987654321', 'mixta', 'Ninguna conocida'),
('70234567', 'Carlos Eduardo', 'Ramirez Soto', 35, '912345678', 'grasa', 'Penicilina'),
('70345678', 'Lucia Fernanda', 'Vargas Lopez', 42, '923456789', 'seca', 'Ninguna'),
('70456789', 'Jose Manuel', 'Castro Rios', 24, '934567890', 'sensible', 'Niquel');

-- Insumos
INSERT INTO insumos (nombre, descripcion, stock_gramos, unidad) VALUES
('Acido Salicilico', 'Exfoliante, antiacne', 250.00, 'g'),
('Niacinamida', 'Anti-inflamatorio, regula sebo', 180.50, 'g'),
('Acido Tranexamico', 'Despigmentante suave', 120.00, 'g'),
('Retinol', 'Anti-edad, renovacion celular', 95.00, 'g'),
('Vitamina C', 'Antioxidante, ilumina piel', 200.00, 'g'),
('Hidroquinona', 'Despigmentante fuerte', 75.00, 'g'),
('Acido Kojico', 'Despigmentante natural', 110.00, 'g'),
('Acido Glicolico', 'Exfoliante quimico', 160.00, 'g'),
('Acido Hialuronico', 'Hidratante profundo', 145.00, 'g'),
('Base Cetomacrogol', 'Base para cremas', 800.00, 'g'),
('Base Locion', 'Base para lociones', 650.00, 'ml'),
('Alantoina', 'Calmante, regenera', 90.00, 'g'),
('Urea', 'Hidratante, queratolitico', 300.00, 'g'),
('Pantenol', 'Reparador, calmante', 130.00, 'g');

-- Formulas (todas apuntan al unico usuario jairo id=1)
-- fecha_entrega es de ejemplo: algunas quedan en el pasado a proposito para poder
-- ver en la demo el aviso de "atrasada" en las que todavia no se entregan.
INSERT INTO formulas (codigo, nombre, descripcion, indicaciones, id_paciente, id_usuario_creador, estado, progreso, fecha_entrega) VALUES
('FM-001', 'Crema aclarante nocturna', 'Crema con efecto despigmentante para manchas faciales',
 'Aplicar en rostro limpio cada noche. Usar protector solar al dia siguiente.',
 1, 1, 'entregado', 100, '2026-07-10'),
('FM-002', 'Locion anti-acne purificante', 'Locion para piel grasa con tendencia acneica',
 'Aplicar 2 veces al dia con algodon despues de limpiar el rostro.',
 2, 1, 'listo', 100, '2026-07-18'),
('FM-003', 'Crema antiedad con retinol', 'Tratamiento antiedad de uso nocturno',
 'Aplicar en rostro y cuello cada noche. Comenzar gradualmente.',
 3, 1, 'en_preparacion', 60, '2026-07-22'),
('FM-004', 'Crema despigmentante intensiva', 'Tratamiento despigmentante intensivo',
 'Aplicar solo de noche en zonas pigmentadas. Estricto uso de SPF50.',
 4, 1, 'en_proceso', 20, '2026-07-25');

-- Detalle de las formulas
INSERT INTO formula_detalle (id_formula, id_insumo, cantidad, unidad) VALUES
(1, 3, 5.00, 'g'), (1, 5, 10.00, 'g'), (1, 10, 35.00, 'g'),
(2, 1, 2.00, 'g'), (2, 2, 5.00, 'g'), (2, 11, 50.00, 'ml'),
(3, 4, 0.50, 'g'), (3, 9, 3.00, 'g'), (3, 14, 5.00, 'g'), (3, 10, 30.00, 'g'),
(4, 6, 4.00, 'g'), (4, 7, 2.00, 'g'), (4, 10, 25.00, 'g');

-- Verificacion
SELECT 'Usuario creado:' AS info, username, nombre_completo FROM usuarios;
SELECT 'Total pacientes:' AS info, COUNT(*) AS total FROM pacientes;
SELECT 'Total insumos:' AS info, COUNT(*) AS total FROM insumos;
SELECT 'Total formulas:' AS info, COUNT(*) AS total FROM formulas;
