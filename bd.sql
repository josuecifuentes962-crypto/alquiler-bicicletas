-- Ejecutar una vez en una base o esquema vacío de PostgreSQL.
BEGIN;

CREATE TABLE bicicleta (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo VARCHAR(7) NOT NULL UNIQUE CHECK (codigo ~ '^BIC-[0-9]{3}$'),
    modelo VARCHAR(100) NOT NULL CHECK (length(trim(modelo)) > 0),
    tarifa_hora NUMERIC(10,2) NOT NULL CHECK (tarifa_hora > 0)
);

CREATE TABLE alquiler (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo VARCHAR(8) NOT NULL UNIQUE CHECK (codigo ~ '^ALQ-[0-9]{4}$'),
    usuario_cedula VARCHAR(10) NOT NULL CHECK (usuario_cedula ~ '^[0-9]{10}$'),
    fecha_inicio TIMESTAMP NOT NULL,
    horas INTEGER NOT NULL CHECK (horas BETWEEN 1 AND 12),
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('ACTIVO', 'FINALIZADO')),
    bicicleta_id BIGINT NOT NULL REFERENCES bicicleta(id),
    -- Titular de la sesión que hizo el alquiler. Los registros de ventanilla no tienen cuenta.
    cuenta VARCHAR(100)
);

-- También impide que dos solicitudes simultáneas reserven la misma bicicleta.
CREATE UNIQUE INDEX alquiler_activo_unico ON alquiler(bicicleta_id) WHERE estado = 'ACTIVO';

INSERT INTO bicicleta (codigo, modelo, tarifa_hora) VALUES
    ('BIC-001', 'Urbana', 2.50),
    ('BIC-002', 'Montaña', 3.50),
    ('BIC-003', 'Plegable', 2.00),
    ('BIC-004', 'Híbrida', 3.00),
    ('BIC-005', 'Paseo', 2.75);

INSERT INTO alquiler (codigo, usuario_cedula, fecha_inicio, horas, estado, bicicleta_id) VALUES
    ('ALQ-0001', '1700000001', '2026-12-15 08:00', 2, 'ACTIVO', 1),
    ('ALQ-0002', '1700000002', '2026-12-15 08:00', 1, 'FINALIZADO', 2),
    ('ALQ-0003', '1700000003', '2026-12-15 08:00', 3, 'ACTIVO', 3),
    ('ALQ-0004', '1700000004', '2026-12-15 08:00', 2, 'FINALIZADO', 4),
    ('ALQ-0005', '1700000005', '2026-12-15 08:00', 4, 'FINALIZADO', 5);

UPDATE alquiler SET cuenta = 'usuario' WHERE codigo = 'ALQ-0001';

COMMIT;
