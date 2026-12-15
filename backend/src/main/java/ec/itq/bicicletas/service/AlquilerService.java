package ec.itq.bicicletas.service;

import ec.itq.bicicletas.dto.Bicicleta;
import ec.itq.bicicletas.dto.Entrada;
import ec.itq.bicicletas.dto.Salida;
import ec.itq.bicicletas.dto.SolicitudAlquiler;
import java.util.List;

public interface AlquilerService {
    List<Salida> listar();
    List<Bicicleta> bicicletas();
    Salida porId(long id);
    Salida porCodigo(String codigo);
    Salida crear(Entrada entrada);
    Salida alquilar(SolicitudAlquiler solicitud);
    Salida devolver(long id);
    Salida editar(long id, Entrada entrada);
    void eliminar(long id);
}
