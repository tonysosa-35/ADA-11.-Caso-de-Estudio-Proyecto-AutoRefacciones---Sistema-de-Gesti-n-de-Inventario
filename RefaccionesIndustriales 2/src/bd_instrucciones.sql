CREATE TABLE sucursales (
    id_sucursal VARCHAR(50) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NOT NULL
);

CREATE TABLE refacciones (
    codigo VARCHAR(50) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    precio NUMERIC(10, 2) NOT NULL,
    tipo_refaccion VARCHAR(50) NOT NULL,
    id_sucursal VARCHAR(50),
    CONSTRAINT fk_sucursal
        FOREIGN KEY (id_sucursal)
        REFERENCES sucursales(id_sucursal)
        ON DELETE CASCADE
);

INSERT INTO sucursales (id_sucursal, nombre, direccion) VALUES ('SUC-01', 'Matriz', 'Centro de Mérida');
