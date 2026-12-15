package ec.itq.bicicletas.service;

import ec.itq.bicicletas.dto.Bicicleta;
import ec.itq.bicicletas.dto.Entrada;
import ec.itq.bicicletas.dto.Salida;
import ec.itq.bicicletas.dto.SolicitudAlquiler;
import ec.itq.bicicletas.repository.AlquilerRepository;
import ec.itq.bicicletas.security.CuentaActual;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static ec.itq.bicicletas.service.AlquilerException.Motivo.*;

@Service
@Transactional(readOnly = true)
public class AlquilerServiceImpl implements AlquilerService {
    private final AlquilerRepository repo;
    private final CuentaActual cuenta;

    public AlquilerServiceImpl(AlquilerRepository repo, CuentaActual cuenta) {
        this.repo = repo;
        this.cuenta = cuenta;
    }

    public List<Salida> listar() {
        return repo.listar(cuenta.filtroAlquileres());
    }

    public List<Bicicleta> bicicletas() {
        return repo.bicicletas();
    }

    public Salida porId(long id) {
        return repo.porId(id, cuenta.filtroAlquileres()).orElseThrow(() -> new AlquilerException(NO_ENCONTRADO));
    }

    public Salida porCodigo(String codigo) {
        return repo.porCodigo(codigo, cuenta.filtroAlquileres())
                .orElseThrow(() -> new AlquilerException(NO_ENCONTRADO));
    }

    @Transactional
    public Salida alquilar(SolicitudAlquiler solicitud) {
        String codigo = repo.siguienteCodigo().orElseThrow(() -> new AlquilerException(SIN_CODIGOS));
        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Guayaquil")).truncatedTo(ChronoUnit.SECONDS);
        return crear(new Entrada(codigo, solicitud.usuarioCedula(), ahora, solicitud.horas(),
                "ACTIVO", solicitud.bicicletaId()));
    }

    @Transactional
    public Salida crear(Entrada entrada) {
        String titular = cuenta.filtroAlquileres();
        validar(entrada, 0);
        if (titular != null && !"ACTIVO".equals(entrada.estado())) {
            throw new AlquilerException(SIN_PERMISO);
        }
        return porId(repo.crear(entrada, titular));
    }

    @Transactional
    public Salida devolver(long id) {
        Salida actual = paraEditar(id, cuenta.filtroAlquileres());
        if (!"ACTIVO".equals(actual.estado())) {
            throw new AlquilerException(YA_FINALIZADO);
        }
        repo.devolver(id);
        return porId(id);
    }

    @Transactional
    public Salida editar(long id, Entrada entrada) {
        String titular = cuenta.filtroAlquileres();
        Salida actual = paraEditar(id, titular);
        if (titular != null) {
            if (!"ACTIVO".equals(actual.estado())) {
                throw new AlquilerException(YA_FINALIZADO);
            }
            if (!actual.codigo().equals(entrada.codigo()) || !actual.usuarioCedula().equals(entrada.usuarioCedula())
                    || !actual.fechaInicio().equals(entrada.fechaInicio())) {
                throw new AlquilerException(SIN_PERMISO);
            }
        }
        validar(entrada, id);
        repo.editar(id, entrada);
        return porId(id);
    }

    private Salida paraEditar(long id, String titular) {
        // La fila queda bloqueada hasta que termine la edición o la devolución.
        return repo.paraEditar(id, titular).orElseThrow(() -> new AlquilerException(NO_ENCONTRADO));
    }

    @Transactional
    public void eliminar(long id) {
        if (repo.eliminar(id) == 0) {
            throw new AlquilerException(NO_ENCONTRADO);
        }
    }

    private void validar(Entrada entrada, long idActual) {
        if (!repo.existeBici(entrada.bicicletaId())) {
            throw new AlquilerException(BICICLETA_INEXISTENTE);
        }
        if ("ACTIVO".equals(entrada.estado()) && repo.tieneOtroActivo(entrada.bicicletaId(), idActual)) {
            throw new AlquilerException(BICICLETA_OCUPADA);
        }
        if (repo.codigoEnUso(entrada.codigo(), idActual)) {
            throw new AlquilerException(CODIGO_DUPLICADO);
        }
    }
}
