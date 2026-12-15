-- ANTEIKU | Esquema SQLite
-- Ejecutar con SQLite (no con SQL*Plus).
-- Activar las claves foraneas en cada conexion JDBC.
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS cliente (
    codigo TEXT NOT NULL PRIMARY KEY CHECK (length(trim(codigo)) BETWEEN 1 AND 20),
    nombre TEXT NOT NULL CHECK (length(trim(nombre)) BETWEEN 1 AND 100),
    telefono TEXT CHECK (telefono IS NULL OR length(telefono) <= 20)
);

CREATE TABLE IF NOT EXISTS producto (
    codigo TEXT NOT NULL PRIMARY KEY
        CHECK (length(trim(codigo)) BETWEEN 1 AND 20),

    nombre TEXT NOT NULL
        CHECK (length(trim(nombre)) BETWEEN 1 AND 100),

    categoria TEXT NOT NULL
        CHECK (length(trim(categoria)) BETWEEN 1 AND 50),

    precio INTEGER NOT NULL
        CHECK (typeof(precio) = 'integer'
            AND precio BETWEEN 1 AND 2147483647),

    precio_grande INTEGER NOT NULL
        CHECK (typeof(precio_grande) = 'integer'
            AND precio_grande BETWEEN 1 AND 2147483647)
);

CREATE TABLE IF NOT EXISTS pedido (
    codigo TEXT NOT NULL PRIMARY KEY CHECK (length(trim(codigo)) BETWEEN 1 AND 20),
    codigo_cliente TEXT NOT NULL,
    fecha TEXT NOT NULL CHECK (length(trim(fecha)) > 0), -- ISO-8601 desde Java
    estado TEXT NOT NULL DEFAULT 'PENDIENTE'
      CHECK (estado IN ('PENDIENTE', 'EN_PREPARACION', 'LISTO', 'ENTREGADO')),
    tipo TEXT NOT NULL CHECK (tipo IN ('LOCAL', 'PARA_LLEVAR')),
    numero_mesa INTEGER,
    nombre_retiro TEXT,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (codigo_cliente)
      REFERENCES cliente (codigo),
    CONSTRAINT ck_pedido_tipo_datos CHECK (
      (tipo = 'LOCAL' AND numero_mesa IS NOT NULL
          AND typeof(numero_mesa) = 'integer'
          AND numero_mesa BETWEEN 1 AND 2147483647
          AND nombre_retiro IS NULL)
          OR
      (tipo = 'PARA_LLEVAR' AND numero_mesa IS NULL
          AND nombre_retiro IS NOT NULL
          AND length(trim(nombre_retiro)) BETWEEN 1 AND 100)
      )
);

CREATE TABLE IF NOT EXISTS detalle_pedido (
    id_detalle INTEGER PRIMARY KEY,
    codigo_pedido TEXT NOT NULL,
    codigo_producto TEXT NOT NULL,
    cantidad INTEGER NOT NULL
      CHECK (typeof(cantidad) = 'integer'
          AND cantidad BETWEEN 1 AND 2147483647),
    precio_unitario INTEGER NOT NULL
      CHECK (typeof(precio_unitario) = 'integer'
          AND precio_unitario BETWEEN 1 AND 2147483647),
    tamano_ml INTEGER CHECK (tamano_ml IN (250, 350)),
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (codigo_pedido)
      REFERENCES pedido (codigo) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (codigo_producto)
      REFERENCES producto (codigo),
    CONSTRAINT ck_detalle_subtotal
      CHECK (cantidad * precio_unitario <= 2147483647)
);

CREATE INDEX IF NOT EXISTS ix_pedido_cliente ON pedido (codigo_cliente);
CREATE INDEX IF NOT EXISTS ix_detalle_pedido ON detalle_pedido (codigo_pedido);
CREATE INDEX IF NOT EXISTS ix_detalle_producto ON detalle_pedido (codigo_producto);

-- El total se calcula en Java; se conserva el precio unitario historico.
-- DAO/Repository debe controlar las transiciones de estado, edicion y
-- eliminacion de pendientes, pedidos con detalles y total sin desbordamiento.
-- Las operaciones que afectan pedido y detalles deben ser transaccionales.
-- Productos iniciales del menú ANTEIKU
INSERT INTO producto
(codigo, nombre, categoria, precio, precio_grande)
VALUES
    ('CAF01', 'Espresso', 'Cafe', 1800, 2200),
    ('CAF02', 'Americano', 'Cafe', 2000, 2500),
    ('CAF03', 'Cortado', 'Cafe', 2200, 2700),
    ('CAF04', 'Cappuccino', 'Cafe', 2800, 3500),
    ('CAF05', 'Latte', 'Cafe', 2800, 3500),
    ('CAF06', 'Flat White', 'Cafe', 3000, 3700),
    ('CAF07', 'Mocaccino', 'Cafe', 3200, 3900),
    ('CAF08', 'Iced Latte', 'Cafe', 3200, 3900),
    ('CAF09', 'Cold Brew', 'Cafe', 3500, 4200),
    ('CAF10', 'Caramel Macchiato', 'Cafe', 3600, 4300)

ON CONFLICT(codigo) DO UPDATE SET
                                  nombre = excluded.nombre,
                                  categoria = excluded.categoria,
                                  precio = excluded.precio,
                                  precio_grande = excluded.precio_grande;