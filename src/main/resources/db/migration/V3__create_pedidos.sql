CREATE TABLE pedidos (
    id UUID PRIMARY KEY,

    numero_pedido VARCHAR(50) NOT NULL,
    cliente_id VARCHAR(50) NOT NULL,
    zona_id VARCHAR(50) NOT NULL,

    fecha_entrega DATE NOT NULL,

    estado VARCHAR(20) NOT NULL
        CHECK (estado IN ('PENDIENTE','CONFIRMADO','ENTREGADO')),

    requiere_refrigeracion BOOLEAN NOT NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_numero_pedido UNIQUE (numero_pedido)
);

CREATE INDEX idx_pedidos_estado_fecha
ON pedidos (estado, fecha_entrega);