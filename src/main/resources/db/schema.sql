CREATE DATABASE IF NOT EXISTS fix_elevator
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE fix_elevator;

CREATE TABLE usuario (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(190) NOT NULL,
    clave VARCHAR(255) NOT NULL,
    rol ENUM('ADMINISTRADOR', 'TECNICO', 'ASESOR_COMERCIAL', 'CLIENTE') NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_usuario_correo (correo)
) ENGINE=InnoDB;

CREATE TABLE tecnico (
    id INT NOT NULL,
    especialidad VARCHAR(120) NOT NULL,
    disponibilidad BOOLEAN NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_tecnico_usuario FOREIGN KEY (id)
        REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE cliente (
    id INT NOT NULL,
    direccion_facturacion VARCHAR(255) NOT NULL,
    telefono VARCHAR(40) NOT NULL,
    nit_cedula VARCHAR(40) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_cliente_nit_cedula (nit_cedula),
    CONSTRAINT fk_cliente_usuario FOREIGN KEY (id)
        REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE ascensor (
    serial VARCHAR(80) NOT NULL,
    modelo VARCHAR(120) NOT NULL,
    ubicacion VARCHAR(255) NOT NULL,
    estado VARCHAR(80) NOT NULL,
    capacidad INT NOT NULL,
    fecha_instalacion DATE NOT NULL,
    cliente_id INT NOT NULL,
    PRIMARY KEY (serial),
    KEY ix_ascensor_cliente (cliente_id),
    CONSTRAINT fk_ascensor_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente (id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_ascensor_capacidad CHECK (capacidad > 0)
) ENGINE=InnoDB;

CREATE TABLE mantenimiento (
    id_ticket INT NOT NULL AUTO_INCREMENT,
    fecha DATE NOT NULL,
    descripcion TEXT NOT NULL,
    tipo VARCHAR(80) NOT NULL,
    stock_minimo INT NOT NULL,
    tecnico_id INT NOT NULL,
    ascensor_serial VARCHAR(80) NOT NULL,
    PRIMARY KEY (id_ticket),
    KEY ix_mantenimiento_tecnico (tecnico_id),
    KEY ix_mantenimiento_ascensor (ascensor_serial),
    CONSTRAINT fk_mantenimiento_tecnico FOREIGN KEY (tecnico_id)
        REFERENCES tecnico (id) ON DELETE RESTRICT,
    CONSTRAINT fk_mantenimiento_ascensor FOREIGN KEY (ascensor_serial)
        REFERENCES ascensor (serial) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_mantenimiento_stock_minimo CHECK (stock_minimo >= 0)
) ENGINE=InnoDB;

CREATE TABLE repuesto (
    codigo VARCHAR(80) NOT NULL,
    cantidad_stock INT NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT chk_repuesto_cantidad_stock CHECK (cantidad_stock >= 0)
) ENGINE=InnoDB;

CREATE TABLE tecnico_ascensor (
    tecnico_id INT NOT NULL,
    ascensor_serial VARCHAR(80) NOT NULL,
    PRIMARY KEY (tecnico_id, ascensor_serial),
    CONSTRAINT fk_tecnico_ascensor_tecnico FOREIGN KEY (tecnico_id)
        REFERENCES tecnico (id) ON DELETE CASCADE,
    CONSTRAINT fk_tecnico_ascensor_ascensor FOREIGN KEY (ascensor_serial)
        REFERENCES ascensor (serial) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE mantenimiento_repuesto (
    id_ticket INT NOT NULL,
    codigo_repuesto VARCHAR(80) NOT NULL,
    PRIMARY KEY (id_ticket, codigo_repuesto),
    KEY ix_mantenimiento_repuesto_codigo (codigo_repuesto),
    CONSTRAINT fk_mantenimiento_repuesto_mantenimiento FOREIGN KEY (id_ticket)
        REFERENCES mantenimiento (id_ticket) ON DELETE CASCADE,
    CONSTRAINT fk_mantenimiento_repuesto_repuesto FOREIGN KEY (codigo_repuesto)
        REFERENCES repuesto (codigo) ON DELETE RESTRICT
) ENGINE=InnoDB;
