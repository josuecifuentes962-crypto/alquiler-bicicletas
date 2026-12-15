package ec.itq.bicicletas.service;
import ec.itq.bicicletas.dto.*; import ec.itq.bicicletas.repository.AlquilerRepository; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus; import java.util.List;
@Service @Transactional public class AlquilerServiceImpl implements AlquilerService {
 private final AlquilerRepository repo; public AlquilerServiceImpl(AlquilerRepository repo){this.repo=repo;}
 public List<Salida> listar(){return repo.listar();} public List<Bicicleta> bicicletas(){return repo.bicicletas();}
 public Salida id(long id){return repo.id(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Alquiler no encontrado"));}
 public Salida codigo(String c){return repo.codigo(c).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Código no encontrado"));}
 private void validar(Entrada e,long id){if(!repo.existeBici(e.bicicletaId()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Bicicleta inexistente"); if(e.estado().equals("ACTIVO") && repo.activo(e.bicicletaId(),id))throw new ResponseStatusException(HttpStatus.CONFLICT,"La bicicleta ya tiene un alquiler activo"); if(repo.codigo(e.codigo()).filter(a->a.id()!=id).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Código duplicado");}
 public Salida crear(Entrada e){validar(e,0);return id(repo.crear(e));} public Salida editar(long id,Entrada e){id(id);validar(e,id);repo.editar(id,e);return id(id);} public void eliminar(long id){id(id);repo.eliminar(id);}
}
