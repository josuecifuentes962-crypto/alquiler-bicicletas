-- Para instalaciones anteriores que ya tienen las tablas de bd.sql.
BEGIN;

ALTER TABLE alquiler ADD COLUMN IF NOT EXISTS cuenta VARCHAR(100);

-- Vincular únicamente la fila de demostración original.
UPDATE alquiler SET cuenta = 'usuario'
WHERE id = 1 AND codigo = 'ALQ-0001' AND usuario_cedula = '1700000001'
  AND fecha_inicio = TIMESTAMP '2026-12-15 08:00' AND bicicleta_id = 1 AND cuenta IS NULL;

COMMIT;
