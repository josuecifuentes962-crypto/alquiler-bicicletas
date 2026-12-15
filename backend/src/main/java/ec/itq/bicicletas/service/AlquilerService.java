package ec.itq.bicicletas.service;
import ec.itq.bicicletas.dto.*; import java.util.List;
public interface AlquilerService { List<Salida> listar(); Salida id(long id); Salida codigo(String codigo); Salida crear(Entrada e); Salida editar(long id,Entrada e); void eliminar(long id); List<Bicicleta> bicicletas(); }
