package ec.itq.bicicletas.repository;
import ec.itq.bicicletas.dto.*; import org.springframework.jdbc.core.JdbcTemplate; import org.springframework.stereotype.Repository; import java.util.*;
@Repository public class AlquilerRepository {
 private final JdbcTemplate db; public AlquilerRepository(JdbcTemplate db){this.db=db;}
 private final String sql="SELECT a.*, b.modelo FROM alquiler a JOIN bicicleta b ON b.id=a.bicicleta_id";
 private List<Salida> buscar(String filtro,Object... args){return db.query(sql+filtro,(r,i)->new Salida(r.getLong("id"),r.getString("codigo"),r.getString("usuario_cedula"),r.getTimestamp("fecha_inicio").toLocalDateTime(),r.getInt("horas"),r.getString("estado"),r.getLong("bicicleta_id"),r.getString("modelo")),args);}
 public List<Salida> listar(){return buscar(" ORDER BY a.id");} public Optional<Salida> id(long id){return buscar(" WHERE a.id=?",id).stream().findFirst();} public Optional<Salida> codigo(String c){return buscar(" WHERE a.codigo=?",c).stream().findFirst();}
 public List<Bicicleta> bicicletas(){return db.query("SELECT * FROM bicicleta ORDER BY id",(r,i)->new Bicicleta(r.getLong("id"),r.getString("codigo"),r.getString("modelo"),r.getBigDecimal("tarifa_hora")));}
 public boolean existeBici(long id){return Boolean.TRUE.equals(db.queryForObject("SELECT EXISTS(SELECT 1 FROM bicicleta WHERE id=?)",Boolean.class,id));}
 public boolean activo(long bici,long id){return Boolean.TRUE.equals(db.queryForObject("SELECT EXISTS(SELECT 1 FROM alquiler WHERE bicicleta_id=? AND estado='ACTIVO' AND id<>?)",Boolean.class,bici,id));}
 public long crear(Entrada e){return db.queryForObject("INSERT INTO alquiler(codigo,usuario_cedula,fecha_inicio,horas,estado,bicicleta_id) VALUES (?,?,?,?,?,?) RETURNING id",Long.class,e.codigo(),e.usuarioCedula(),e.fechaInicio(),e.horas(),e.estado(),e.bicicletaId());}
 public void editar(long id,Entrada e){db.update("UPDATE alquiler SET codigo=?,usuario_cedula=?,fecha_inicio=?,horas=?,estado=?,bicicleta_id=? WHERE id=?",e.codigo(),e.usuarioCedula(),e.fechaInicio(),e.horas(),e.estado(),e.bicicletaId(),id);}
 public void eliminar(long id){db.update("DELETE FROM alquiler WHERE id=?",id);}
}
