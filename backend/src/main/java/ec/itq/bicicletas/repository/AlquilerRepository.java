package ec.itq.bicicletas.repository;

import ec.itq.bicicletas.dto.Bicicleta;
import ec.itq.bicicletas.dto.Entrada;
import ec.itq.bicicletas.dto.Salida;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AlquilerRepository {
    private static final String CONSULTA = """
            SELECT a.id, a.codigo, a.usuario_cedula, a.fecha_inicio, a.horas,
                   a.estado, a.bicicleta_id, b.modelo
            FROM alquiler a JOIN bicicleta b ON b.id = a.bicicleta_id
            """;
    private static final DataClassRowMapper<Salida> ALQUILER = new DataClassRowMapper<>(Salida.class);
    private final JdbcTemplate db;

    public AlquilerRepository(JdbcTemplate db) {
        this.db = db;
    }

    // Solo el administrador consulta sin el filtro de cuenta.
    private static final String ACCESO = "(CAST(? AS varchar) IS NULL OR a.cuenta = ?)";

    public List<Salida> listar(String cuenta) {
        return db.query(CONSULTA + " WHERE " + ACCESO + " ORDER BY a.id DESC", ALQUILER, cuenta, cuenta);
    }

    public Optional<Salida> porId(long id, String cuenta) {
        return db.query(CONSULTA + " WHERE a.id = ? AND " + ACCESO, ALQUILER, id, cuenta, cuenta)
                .stream().findFirst();
    }

    public Optional<Salida> paraEditar(long id, String cuenta) {
        return db.query(CONSULTA + " WHERE a.id = ? AND " + ACCESO + " FOR UPDATE OF a",
                        ALQUILER, id, cuenta, cuenta).stream().findFirst();
    }

    public Optional<Salida> porCodigo(String codigo, String cuenta) {
        return db.query(CONSULTA + " WHERE a.codigo = ? AND " + ACCESO, ALQUILER, codigo, cuenta, cuenta)
                .stream().findFirst();
    }

    public boolean codigoEnUso(String codigo, long excluirId) {
        return Boolean.TRUE.equals(db.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM alquiler WHERE codigo = ? AND id <> ?)",
                Boolean.class, codigo, excluirId));
    }

    public Optional<String> siguienteCodigo() {
        // Dos altas simultáneas deben recibir códigos distintos aunque elijan bicicletas diferentes.
        // El bloqueo se libera al terminar la transacción que inserta el alquiler.
        db.execute("SELECT pg_advisory_xact_lock('alquiler'::regclass::oid::bigint)");
        return db.queryForList("""
                SELECT 'ALQ-' || lpad(n::text, 4, '0') AS codigo
                FROM generate_series(1, 9999) AS n
                WHERE NOT EXISTS (SELECT 1 FROM alquiler a
                                  WHERE a.codigo = 'ALQ-' || lpad(n::text, 4, '0'))
                ORDER BY n LIMIT 1
                """, String.class).stream().findFirst();
    }

    public List<Bicicleta> bicicletas() {
        return db.query("""
                SELECT b.id, b.codigo, b.modelo, b.tarifa_hora,
                       NOT EXISTS (SELECT 1 FROM alquiler a
                                   WHERE a.bicicleta_id = b.id AND a.estado = 'ACTIVO') AS disponible
                FROM bicicleta b ORDER BY b.codigo
                """,
                new DataClassRowMapper<>(Bicicleta.class));
    }

    public boolean existeBici(long id) {
        return Boolean.TRUE.equals(db.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM bicicleta WHERE id = ?)", Boolean.class, id));
    }

    public boolean tieneOtroActivo(long bicicletaId, long excluirId) {
        return Boolean.TRUE.equals(db.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM alquiler
                              WHERE bicicleta_id = ? AND estado = 'ACTIVO' AND id <> ?)
                """, Boolean.class, bicicletaId, excluirId));
    }

    public long crear(Entrada e, String cuenta) {
        return db.queryForObject("""
                INSERT INTO alquiler (codigo, usuario_cedula, fecha_inicio, horas, estado, bicicleta_id, cuenta)
                VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id
                """, Long.class, e.codigo(), e.usuarioCedula(), e.fechaInicio(),
                e.horas(), e.estado(), e.bicicletaId(), cuenta);
    }

    public int editar(long id, Entrada e) {
        return db.update("""
                UPDATE alquiler SET cuenta = CASE WHEN usuario_cedula = ? THEN cuenta ELSE NULL END,
                    codigo = ?, usuario_cedula = ?, fecha_inicio = ?,
                    horas = ?, estado = ?, bicicleta_id = ? WHERE id = ?
                """, e.usuarioCedula(), e.codigo(), e.usuarioCedula(), e.fechaInicio(),
                e.horas(), e.estado(), e.bicicletaId(), id);
    }

    public void devolver(long id) {
        db.update("UPDATE alquiler SET estado = 'FINALIZADO' WHERE id = ?", id);
    }

    public int eliminar(long id) {
        return db.update("DELETE FROM alquiler WHERE id = ?", id);
    }
}
