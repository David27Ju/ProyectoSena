-- ============================================================================
-- MUCRAFT - Sistema de Gestión Ganadera
-- Script completo de creación de base de datos (MySQL 8.0+)
-- Esquema: Mucraft_Proyecto_Sena
-- Cubre: RF-01 a RF-28 y RNF-01, RNF-04, RNF-05
-- ============================================================================

CREATE DATABASE IF NOT EXISTS Mucraft_Proyecto_Sena
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE Mucraft_Proyecto_Sena;

-- ============================================================================
-- 1. CATÁLOGOS BASE DE USUARIOS Y SEGURIDAD (RF-01, RF-02, RF-05, RF-25)
-- ============================================================================

CREATE TABLE IF NOT EXISTS roles (
  id_rol INT NOT NULL AUTO_INCREMENT,
  nombre_rol VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_rol),
  UNIQUE KEY nombre_rol (nombre_rol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS estado_usuarios (
  id_estado INT NOT NULL AUTO_INCREMENT,
  nombre_estado VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_estado),
  UNIQUE KEY nombre_estado (nombre_estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS motivos_bloqueo (
  id_motivo INT NOT NULL AUTO_INCREMENT,
  descripcion_motivo VARCHAR(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_motivo),
  UNIQUE KEY descripcion_motivo (descripcion_motivo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tipos_documento (
  id_tipo_documento INT NOT NULL AUTO_INCREMENT,
  nombre_tipo_documento VARCHAR(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_tipo_documento),
  UNIQUE KEY nombre_tipo_documento (nombre_tipo_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS generos (
  id_genero INT NOT NULL AUTO_INCREMENT,
  nombre_genero VARCHAR(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_genero),
  UNIQUE KEY nombre_genero (nombre_genero)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS usuarios (
  id_tipo_documento INT NOT NULL,
  numero_documento VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  primer_nombre VARCHAR(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  segundo_nombre VARCHAR(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  primer_apellido VARCHAR(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  segundo_apellido VARCHAR(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  id_genero INT NOT NULL,
  correo VARCHAR(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  telefono VARCHAR(15) COLLATE utf8mb4_unicode_ci NOT NULL,
  contrasena_hash VARCHAR(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  id_rol INT NOT NULL,
  id_estado INT NOT NULL DEFAULT 1,
  id_motivo_bloqueo INT DEFAULT NULL,
  intentos_fallidos INT NOT NULL DEFAULT 0,
  bloqueado_hasta DATETIME DEFAULT NULL,
  PRIMARY KEY (id_tipo_documento, numero_documento),
  UNIQUE KEY correo (correo),
  UNIQUE KEY telefono (telefono),
  KEY fk_usr_genero (id_genero),
  KEY fk_usr_rol (id_rol),
  KEY fk_usr_estado (id_estado),
  KEY fk_usr_motivo (id_motivo_bloqueo),
  CONSTRAINT fk_usr_estado FOREIGN KEY (id_estado) REFERENCES estado_usuarios (id_estado),
  CONSTRAINT fk_usr_genero FOREIGN KEY (id_genero) REFERENCES generos (id_genero),
  CONSTRAINT fk_usr_motivo FOREIGN KEY (id_motivo_bloqueo) REFERENCES motivos_bloqueo (id_motivo),
  CONSTRAINT fk_usr_rol FOREIGN KEY (id_rol) REFERENCES roles (id_rol),
  CONSTRAINT fk_usr_tipo_doc FOREIGN KEY (id_tipo_documento) REFERENCES tipos_documento (id_tipo_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 2. UBICACIÓN GEOGRÁFICA, FINCAS Y ASIGNACIÓN DE PERSONAL (RF-08..RF-12)
-- ============================================================================

CREATE TABLE IF NOT EXISTS departamentos (
  id_departamento INT NOT NULL AUTO_INCREMENT,
  nombre_departamento VARCHAR(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_departamento),
  UNIQUE KEY uk_departamento_nombre (nombre_departamento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS municipios (
  id_municipio INT NOT NULL AUTO_INCREMENT,
  id_departamento INT NOT NULL,
  nombre_municipio VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_municipio),
  UNIQUE KEY uk_municipio_depto (id_departamento, nombre_municipio),
  CONSTRAINT fk_mun_departamento FOREIGN KEY (id_departamento) REFERENCES departamentos (id_departamento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fincas (
  id_finca INT NOT NULL AUTO_INCREMENT,
  nombre_finca VARCHAR(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  denominacion_predio VARCHAR(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  propietario VARCHAR(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  id_municipio INT NOT NULL,
  vereda_sector VARCHAR(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  extension_hectareas DECIMAL(10,2) DEFAULT NULL,
  fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_finca),
  UNIQUE KEY uk_finca_denominacion (denominacion_predio),
  UNIQUE KEY uk_finca_nombre_municipio (nombre_finca, id_municipio),
  KEY idx_finca_municipio (id_municipio),
  CONSTRAINT chk_finca_hectareas CHECK (extension_hectareas IS NULL OR extension_hectareas > 0),
  CONSTRAINT fk_finca_municipio FOREIGN KEY (id_municipio) REFERENCES municipios (id_municipio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS finca_empleados (
  id_finca INT NOT NULL,
  id_tipo_documento INT NOT NULL,
  numero_documento VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  fecha_asignacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_finca, id_tipo_documento, numero_documento),
  KEY idx_fe_usuario (id_tipo_documento, numero_documento),
  CONSTRAINT fk_fe_finca FOREIGN KEY (id_finca) REFERENCES fincas (id_finca),
  CONSTRAINT fk_fe_usuario FOREIGN KEY (id_tipo_documento, numero_documento)
    REFERENCES usuarios (id_tipo_documento, numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 3. LOTES Y AUDITORÍA GENERAL (RF-13, RF-14)
-- ============================================================================

CREATE TABLE IF NOT EXISTS lotes (
  id_lote INT NOT NULL AUTO_INCREMENT,
  id_finca INT NOT NULL,
  nombre_lote VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  codigo_lote VARCHAR(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_lote),
  UNIQUE KEY uk_lote_codigo_finca (id_finca, codigo_lote),
  KEY idx_lote_finca (id_finca),
  CONSTRAINT fk_lote_finca FOREIGN KEY (id_finca) REFERENCES fincas (id_finca)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS auditoria_general (
  id_auditoria BIGINT NOT NULL AUTO_INCREMENT,
  tabla_afectada VARCHAR(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  id_registro VARCHAR(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  accion VARCHAR(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  detalle TEXT COLLATE utf8mb4_unicode_ci NOT NULL,
  id_tipo_documento_usuario INT NOT NULL,
  numero_documento_usuario VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  fecha_evento DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_auditoria),
  KEY idx_auditoria_tabla_fecha (tabla_afectada, fecha_evento),
  CONSTRAINT fk_aud_usuario FOREIGN KEY (id_tipo_documento_usuario, numero_documento_usuario)
    REFERENCES usuarios (id_tipo_documento, numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 4. INVENTARIO ANIMAL, GENEALOGÍA Y BITÁCORA INMUTABLE (RF-20..RF-24)
-- ============================================================================

CREATE TABLE IF NOT EXISTS tipos_animal (
  id_tipo_animal INT NOT NULL AUTO_INCREMENT,
  nombre_tipo VARCHAR(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_tipo_animal),
  UNIQUE KEY uk_tipo_animal (nombre_tipo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS especies_categoria (
  id_especie_categoria INT NOT NULL AUTO_INCREMENT,
  id_tipo_animal INT NOT NULL,
  nombre_categoria VARCHAR(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_especie_categoria),
  UNIQUE KEY uk_especie_tipo (id_tipo_animal, nombre_categoria),
  CONSTRAINT fk_esp_tipo_animal FOREIGN KEY (id_tipo_animal) REFERENCES tipos_animal (id_tipo_animal)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS razas (
  id_raza INT NOT NULL AUTO_INCREMENT,
  id_tipo_animal INT NOT NULL,
  nombre_raza VARCHAR(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_raza),
  UNIQUE KEY uk_raza_tipo (id_tipo_animal, nombre_raza),
  CONSTRAINT fk_raza_tipo_animal FOREIGN KEY (id_tipo_animal) REFERENCES tipos_animal (id_tipo_animal)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS generos_animal (
  id_genero_animal INT NOT NULL AUTO_INCREMENT,
  nombre_genero VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_genero_animal),
  UNIQUE KEY uk_genero_animal (nombre_genero)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS origenes_animal (
  id_origen INT NOT NULL AUTO_INCREMENT,
  nombre_origen VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_origen),
  UNIQUE KEY uk_origen_animal (nombre_origen)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS estados_animal (
  id_estado_animal INT NOT NULL AUTO_INCREMENT,
  nombre_estado VARCHAR(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_estado_animal),
  UNIQUE KEY uk_estado_animal (nombre_estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS animales (
  id_animal BIGINT NOT NULL AUTO_INCREMENT,
  id_lote INT NOT NULL,
  codigo_nfc VARCHAR(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  codigo_nfc_activo VARCHAR(60) COLLATE utf8mb4_unicode_ci
    GENERATED ALWAYS AS (IF(id_estado_animal = 1, codigo_nfc, NULL)) STORED,
  nombre VARCHAR(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  id_tipo_animal INT NOT NULL,
  id_especie_categoria INT NOT NULL,
  id_raza INT NOT NULL,
  id_genero_animal INT NOT NULL,
  edad_anios DECIMAL(5,2) DEFAULT NULL,
  id_origen INT NOT NULL,
  id_estado_animal INT NOT NULL DEFAULT 1,
  id_madre BIGINT DEFAULT NULL,
  id_padre BIGINT DEFAULT NULL,
  observaciones TEXT COLLATE utf8mb4_unicode_ci,
  fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_animal),
  UNIQUE KEY uk_animal_nfc_activo (codigo_nfc_activo),
  KEY idx_animal_lote_estado (id_lote, id_estado_animal),
  KEY idx_animal_nfc (codigo_nfc),
  KEY idx_animal_tipo_raza (id_tipo_animal, id_raza),
  CONSTRAINT fk_ani_lote FOREIGN KEY (id_lote) REFERENCES lotes (id_lote),
  CONSTRAINT fk_ani_tipo FOREIGN KEY (id_tipo_animal) REFERENCES tipos_animal (id_tipo_animal),
  CONSTRAINT fk_ani_especie FOREIGN KEY (id_especie_categoria) REFERENCES especies_categoria (id_especie_categoria),
  CONSTRAINT fk_ani_raza FOREIGN KEY (id_raza) REFERENCES razas (id_raza),
  CONSTRAINT fk_ani_genero FOREIGN KEY (id_genero_animal) REFERENCES generos_animal (id_genero_animal),
  CONSTRAINT fk_ani_origen FOREIGN KEY (id_origen) REFERENCES origenes_animal (id_origen),
  CONSTRAINT fk_ani_estado FOREIGN KEY (id_estado_animal) REFERENCES estados_animal (id_estado_animal),
  CONSTRAINT fk_ani_madre FOREIGN KEY (id_madre) REFERENCES animales (id_animal),
  CONSTRAINT fk_ani_padre FOREIGN KEY (id_padre) REFERENCES animales (id_animal)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS animal_historial (
  id_historial BIGINT NOT NULL AUTO_INCREMENT,
  id_animal BIGINT NOT NULL,
  fecha_cambio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  id_tipo_documento_usuario INT NOT NULL,
  numero_documento_usuario VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  campo_modificado VARCHAR(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  dato_anterior TEXT COLLATE utf8mb4_unicode_ci,
  dato_nuevo TEXT COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (id_historial),
  KEY idx_ani_hist_animal_fecha (id_animal, fecha_cambio),
  CONSTRAINT fk_anihist_animal FOREIGN KEY (id_animal) REFERENCES animales (id_animal),
  CONSTRAINT fk_anihist_usuario FOREIGN KEY (id_tipo_documento_usuario, numero_documento_usuario)
    REFERENCES usuarios (id_tipo_documento, numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 5. TAREAS OPERATIVAS E HISTORIAL INMUTABLE (RF-15..RF-19)
-- ============================================================================

CREATE TABLE IF NOT EXISTS tipos_tarea (
  id_tipo_tarea INT NOT NULL AUTO_INCREMENT,
  nombre_tipo VARCHAR(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_tipo_tarea),
  UNIQUE KEY uk_tipo_tarea (nombre_tipo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS detalles_tarea (
  id_detalle_tarea INT NOT NULL AUTO_INCREMENT,
  id_tipo_tarea INT NOT NULL,
  nombre_detalle VARCHAR(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_detalle_tarea),
  UNIQUE KEY uk_detalle_tipo_tarea (id_tipo_tarea, nombre_detalle),
  CONSTRAINT fk_det_tipo_tarea FOREIGN KEY (id_tipo_tarea) REFERENCES tipos_tarea (id_tipo_tarea)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS prioridades_tarea (
  id_prioridad INT NOT NULL AUTO_INCREMENT,
  nombre_prioridad VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_prioridad),
  UNIQUE KEY uk_prioridad_tarea (nombre_prioridad)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS estados_tarea (
  id_estado_tarea INT NOT NULL AUTO_INCREMENT,
  nombre_estado VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_estado_tarea),
  UNIQUE KEY uk_estado_tarea (nombre_estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tareas (
  id_tarea BIGINT NOT NULL AUTO_INCREMENT,
  titulo VARCHAR(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  id_finca INT NOT NULL,
  id_lote INT DEFAULT NULL,
  id_animal BIGINT DEFAULT NULL,
  id_tipo_tarea INT NOT NULL,
  id_detalle_tarea INT DEFAULT NULL,
  id_prioridad INT NOT NULL,
  id_estado_tarea INT NOT NULL DEFAULT 1,
  fecha_ejecucion DATE NOT NULL,
  hora_ejecucion TIME DEFAULT NULL,
  cualquier_hora BOOLEAN NOT NULL DEFAULT FALSE,
  descripcion TEXT COLLATE utf8mb4_unicode_ci,
  fecha_resolucion DATETIME DEFAULT NULL,
  creado_por_tipo_doc INT NOT NULL,
  creado_por_num_doc VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_tarea),
  KEY idx_tarea_finca_estado (id_finca, id_estado_tarea, fecha_ejecucion),
  KEY idx_tarea_lote (id_lote),
  KEY idx_tarea_animal (id_animal),
  CONSTRAINT fk_tar_finca FOREIGN KEY (id_finca) REFERENCES fincas (id_finca),
  CONSTRAINT fk_tar_lote FOREIGN KEY (id_lote) REFERENCES lotes (id_lote),
  CONSTRAINT fk_tar_animal FOREIGN KEY (id_animal) REFERENCES animales (id_animal),
  CONSTRAINT fk_tar_tipo FOREIGN KEY (id_tipo_tarea) REFERENCES tipos_tarea (id_tipo_tarea),
  CONSTRAINT fk_tar_detalle FOREIGN KEY (id_detalle_tarea) REFERENCES detalles_tarea (id_detalle_tarea),
  CONSTRAINT fk_tar_prioridad FOREIGN KEY (id_prioridad) REFERENCES prioridades_tarea (id_prioridad),
  CONSTRAINT fk_tar_estado FOREIGN KEY (id_estado_tarea) REFERENCES estados_tarea (id_estado_tarea),
  CONSTRAINT fk_tar_creador FOREIGN KEY (creado_por_tipo_doc, creado_por_num_doc)
    REFERENCES usuarios (id_tipo_documento, numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tarea_asignados (
  id_tarea BIGINT NOT NULL,
  id_tipo_documento INT NOT NULL,
  numero_documento VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_tarea, id_tipo_documento, numero_documento),
  KEY idx_ta_usuario (id_tipo_documento, numero_documento),
  CONSTRAINT fk_ta_tarea FOREIGN KEY (id_tarea) REFERENCES tareas (id_tarea),
  CONSTRAINT fk_ta_usuario FOREIGN KEY (id_tipo_documento, numero_documento)
    REFERENCES usuarios (id_tipo_documento, numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tarea_historial (
  id_historial BIGINT NOT NULL AUTO_INCREMENT,
  id_tarea BIGINT NOT NULL,
  fecha_evento DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  id_tipo_documento_usuario INT NOT NULL,
  numero_documento_usuario VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  accion VARCHAR(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  estado_nuevo VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  observacion TEXT COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_historial),
  KEY idx_tarhist_tarea_fecha (id_tarea, fecha_evento),
  CONSTRAINT fk_tarhist_tarea FOREIGN KEY (id_tarea) REFERENCES tareas (id_tarea),
  CONSTRAINT fk_tarhist_usuario FOREIGN KEY (id_tipo_documento_usuario, numero_documento_usuario)
    REFERENCES usuarios (id_tipo_documento, numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 6. SANIDAD E HISTORIAL CLÍNICO INMUTABLE (RF-27, RF-28)
-- ============================================================================

CREATE TABLE IF NOT EXISTS categorias_evento_clinico (
  id_categoria_evento INT NOT NULL AUTO_INCREMENT,
  nombre_categoria VARCHAR(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (id_categoria_evento),
  UNIQUE KEY uk_cat_evento_clinico (nombre_categoria)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS eventos_clinicos (
  id_evento_clinico BIGINT NOT NULL AUTO_INCREMENT,
  id_finca INT NOT NULL,
  id_animal BIGINT NOT NULL,
  id_lote_origen INT DEFAULT NULL,
  id_categoria_evento INT NOT NULL,
  procedimiento_medicamento VARCHAR(160) COLLATE utf8mb4_unicode_ci NOT NULL,
  fecha_evento DATETIME NOT NULL,
  responsable_tipo_doc INT NOT NULL,
  responsable_num_doc VARCHAR(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  observaciones TEXT COLLATE utf8mb4_unicode_ci,
  fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_evento_clinico),
  KEY idx_evclin_finca_fecha (id_finca, fecha_evento),
  KEY idx_evclin_animal_fecha (id_animal, fecha_evento),
  CONSTRAINT fk_evclin_finca FOREIGN KEY (id_finca) REFERENCES fincas (id_finca),
  CONSTRAINT fk_evclin_animal FOREIGN KEY (id_animal) REFERENCES animales (id_animal),
  CONSTRAINT fk_evclin_lote FOREIGN KEY (id_lote_origen) REFERENCES lotes (id_lote),
  CONSTRAINT fk_evclin_cat FOREIGN KEY (id_categoria_evento) REFERENCES categorias_evento_clinico (id_categoria_evento),
  CONSTRAINT fk_evclin_resp FOREIGN KEY (responsable_tipo_doc, responsable_num_doc)
    REFERENCES usuarios (id_tipo_documento, numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 7. DATOS SEMILLA DE CATÁLOGOS (Idempotente con INSERT IGNORE)
-- ============================================================================

INSERT IGNORE INTO roles (id_rol, nombre_rol) VALUES
  (1, 'Administrador'),
  (2, 'Supervisor'),
  (3, 'Agente');

INSERT IGNORE INTO estado_usuarios (id_estado, nombre_estado) VALUES
  (1, 'Activo'),
  (2, 'Bloqueado');

INSERT IGNORE INTO motivos_bloqueo (id_motivo, descripcion_motivo) VALUES
  (1, 'Baja médica / Incapacidad temporal'),
  (2, 'Despido / Terminación de contrato'),
  (3, 'Suspensión disciplinaria'),
  (4, 'Fallecimiento'),
  (5, 'Excedencia / Permiso no retribuido'),
  (6, 'Error de creación');

INSERT IGNORE INTO tipos_documento (id_tipo_documento, nombre_tipo_documento) VALUES
  (1, 'Cédula de Ciudadanía'),
  (2, 'Documento Extranjero'),
  (3, 'Pasaporte');

INSERT IGNORE INTO generos (id_genero, nombre_genero) VALUES
  (1, 'Masculino'),
  (2, 'Femenino'),
  (3, 'Prefiere no decirlo');

-- Catálogos geográficos iniciales (ampliables según cobertura)
INSERT IGNORE INTO departamentos (id_departamento, nombre_departamento) VALUES
  (1, 'Antioquia'),
  (2, 'Cundinamarca'),
  (3, 'Santander'),
  (4, 'Valle del Cauca'),
  (5, 'Boyacá');

INSERT IGNORE INTO municipios (id_municipio, id_departamento, nombre_municipio) VALUES
  (1, 1, 'Medellín'),
  (2, 1, 'Rionegro'),
  (3, 2, 'Bogotá D.C.'),
  (4, 2, 'Chía'),
  (5, 3, 'Bucaramanga'),
  (6, 4, 'Cali'),
  (7, 5, 'Tunja');

-- Catálogos de Inventario Animal
INSERT IGNORE INTO tipos_animal (id_tipo_animal, nombre_tipo) VALUES
  (1, 'Bovino'),
  (2, 'Equino'),
  (3, 'Porcino'),
  (4, 'Ovino'),
  (5, 'Caprino');

INSERT IGNORE INTO especies_categoria (id_especie_categoria, id_tipo_animal, nombre_categoria) VALUES
  (1, 1, 'Vaca'),
  (2, 1, 'Toro'),
  (3, 1, 'Ternero'),
  (4, 1, 'Novillo'),
  (5, 2, 'Yegua'),
  (6, 2, 'Caballo'),
  (7, 3, 'Cerdo de cría'),
  (8, 3, 'Lechón');

INSERT IGNORE INTO razas (id_raza, id_tipo_animal, nombre_raza) VALUES
  (1, 1, 'Holstein'),
  (2, 1, 'Brahman'),
  (3, 1, 'Normando'),
  (4, 1, 'Jersey'),
  (5, 1, 'Gyr'),
  (6, 2, 'Criollo Colombiano'),
  (7, 3, 'Landrace');

INSERT IGNORE INTO generos_animal (id_genero_animal, nombre_genero) VALUES
  (1, 'Hembra'),
  (2, 'Macho');

INSERT IGNORE INTO origenes_animal (id_origen, nombre_origen) VALUES
  (1, 'Compra'),
  (2, 'Crianza');

INSERT IGNORE INTO estados_animal (id_estado_animal, nombre_estado) VALUES
  (1, 'Activo'),
  (2, 'Muerto'),
  (3, 'Vendido'),
  (4, 'Error de creación');

-- Catálogos de Tareas
INSERT IGNORE INTO tipos_tarea (id_tipo_tarea, nombre_tipo) VALUES
  (1, 'Sanidad'),
  (2, 'Mantenimiento'),
  (3, 'Control'),
  (4, 'Manejo'),
  (5, 'Alimentación');

INSERT IGNORE INTO detalles_tarea (id_detalle_tarea, id_tipo_tarea, nombre_detalle) VALUES
  (1, 1, 'Vacunación'),
  (2, 1, 'Revisión veterinaria'),
  (3, 2, 'Inspección de bebederos'),
  (4, 3, 'Pesaje individual'),
  (5, 4, 'Traslado entre lotes'),
  (6, 5, 'Control de ración');

INSERT IGNORE INTO prioridades_tarea (id_prioridad, nombre_prioridad) VALUES
  (1, 'Alta'),
  (2, 'Media'),
  (3, 'Baja');

INSERT IGNORE INTO estados_tarea (id_estado_tarea, nombre_estado) VALUES
  (1, 'Pendiente'),
  (2, 'Actualizada'),
  (3, 'Aplazada'),
  (4, 'Cerrada');

-- Catálogos de Sanidad
INSERT IGNORE INTO categorias_evento_clinico (id_categoria_evento, nombre_categoria) VALUES
  (1, 'Vacunación'),
  (2, 'Desparasitación'),
  (3, 'Diagnóstico'),
  (4, 'Tratamiento'),
  (5, 'Control Reproductivo'),
  (6, 'Cirugía');

-- ============================================================================
-- NOTA: Si ejecutas este script en un servidor MySQL totalmente vacío,
-- crea el primer Administrador generando un hash BCrypt (costo >= 10)
-- con Spring Security y ejecutando un INSERT en `usuarios`:
-- INSERT INTO usuarios (id_tipo_documento, numero_documento, primer_nombre,
--   primer_apellido, id_genero, correo, telefono, contrasena_hash, id_rol, id_estado)
-- VALUES (1, '1095933861', 'Juan', 'Bernal', 1, 'admin@mucraft.com',
--   '3000000000', '<HASH_BCRYPT_GENERADO>', 1, 1);
-- ============================================================================
