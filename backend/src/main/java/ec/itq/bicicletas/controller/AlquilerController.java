package ec.itq.bicicletas.controller;

import ec.itq.bicicletas.dto.Bicicleta;
import ec.itq.bicicletas.dto.Entrada;
import ec.itq.bicicletas.dto.Salida;
import ec.itq.bicicletas.dto.SolicitudAlquiler;
import ec.itq.bicicletas.service.AlquilerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class AlquilerController {
    private final AlquilerService service;

    public AlquilerController(AlquilerService service) {
        this.service = service;
    }

    @GetMapping("/bicicletas")
    public List<Bicicleta> bicicletas() {
        return service.bicicletas();
    }

    @GetMapping("/alquileres")
    public List<Salida> listar() {
        return service.listar();
    }

    @GetMapping("/alquileres/{id}")
    public Salida consultar(@PathVariable long id) {
        return service.porId(id);
    }

    @PostMapping("/alquileres")
    public ResponseEntity<Salida> crear(@Valid @RequestBody Entrada entrada) {
        return creado(service.crear(entrada));
    }

    @PostMapping("/mis-alquileres")
    public ResponseEntity<Salida> alquilar(@Valid @RequestBody SolicitudAlquiler solicitud) {
        return creado(service.alquilar(solicitud));
    }

    @PatchMapping("/mis-alquileres/{id}/devolver")
    public Salida devolver(@PathVariable long id) {
        return service.devolver(id);
    }

    private ResponseEntity<Salida> creado(Salida nuevo) {
        return ResponseEntity.created(URI.create("/api/v1/alquileres/" + nuevo.id())).body(nuevo);
    }

    @PutMapping("/alquileres/{id}")
    public Salida editar(@PathVariable long id, @Valid @RequestBody Entrada entrada) {
        return service.editar(id, entrada);
    }

    @DeleteMapping("/alquileres/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
