package ec.itq.bicicletas;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.itq.bicicletas.dto.Salida;
import ec.itq.bicicletas.dto.Entrada;
import ec.itq.bicicletas.repository.AlquilerRepository;
import ec.itq.bicicletas.service.AlquilerException;
import ec.itq.bicicletas.service.AlquilerService;
import ec.itq.bicicletas.soap.ConsultaSoap;
import org.apache.cxf.binding.soap.SoapFault;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "app.user.password=User123!", "app.admin.password=Admin123!",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration"
})
@AutoConfigureMockMvc
class AlquilerTest {
    private static final String RUTA = "/api/v1/alquileres";
    private static final String DATOS = """
            {"codigo":"ALQ-0006","usuarioCedula":"0123456789","fechaInicio":"2026-12-16T09:15",
             "horas":2,"estado":"ACTIVO","bicicletaId":2}
            """;

    @Autowired MockMvc api;
    @Autowired ObjectMapper json;
    @MockitoBean AlquilerRepository repo;

    private String login(String usuario, String clave) throws Exception {
        var respuesta = api.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                        .content(json.writeValueAsBytes(new ec.itq.bicicletas.security.Login.Credenciales(usuario, clave))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.expiresAt").exists())
                .andReturn().getResponse();
        return "Bearer " + json.readTree(respuesta.getContentAsByteArray()).get("token").asText();
    }

    @Test
    void requiereJwtValido() throws Exception {
        api.perform(get(RUTA)).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        api.perform(get("/api/v1/bicicletas").header("Authorization", "Bearer invalido"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        api.perform(post("/soap/alquileres")).andExpect(status().isUnauthorized());
        verifyNoInteractions(repo);
    }

    @Test
    void soloAdministradorElimina() throws Exception {
        when(repo.eliminar(6)).thenReturn(1);
        api.perform(delete(RUTA + "/6").header("Authorization", login("usuario", "User123!")))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        verifyNoInteractions(repo);
        api.perform(delete(RUTA + "/6").header("Authorization", login("admin", "Admin123!")))
                .andExpect(status().isNoContent());
        verify(repo).eliminar(6);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "13", "1.5", "null"})
    void horasInvalidasSeRechazanAntesDePersistir(String horas) throws Exception {
        api.perform(post(RUTA).header("Authorization", login("usuario", "User123!")).contentType(APPLICATION_JSON)
                        .content(DATOS.replace("\"horas\":2", "\"horas\":" + horas)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.horas").isNotEmpty());
        verifyNoInteractions(repo);
    }

    @Test
    void rechazaOtraReservaActiva() throws Exception {
        when(repo.existeBici(2)).thenReturn(true);
        when(repo.tieneOtroActivo(2, 0)).thenReturn(true);
        api.perform(post(RUTA).header("Authorization", login("usuario", "User123!"))
                        .contentType(APPLICATION_JSON).content(DATOS))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.campos.bicicletaId").isNotEmpty());
        verify(repo, never()).crear(any(), any());
    }

    @Test
    void permiteEditarElPropioAlquilerActivo() throws Exception {
        var alquiler = new Salida(6L, "ALQ-0006", "0123456789", LocalDateTime.parse("2026-12-16T09:15"),
                2, "ACTIVO", 2L, "Montaña");
        when(repo.porId(6, "usuario")).thenReturn(Optional.of(alquiler));
        when(repo.paraEditar(6, "usuario")).thenReturn(Optional.of(alquiler));
        when(repo.existeBici(2)).thenReturn(true);
        when(repo.editar(eq(6L), any())).thenReturn(1);
        api.perform(put(RUTA + "/6").header("Authorization", login("usuario", "User123!"))
                        .contentType(APPLICATION_JSON).content(DATOS))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(6));
        verify(repo).tieneOtroActivo(2, 6);
    }

    @Test
    void conflictoDeBaseResponde409() throws Exception {
        when(repo.existeBici(2)).thenReturn(true);
        when(repo.crear(any(), eq("usuario"))).thenThrow(new DuplicateKeyException("índice único"));
        api.perform(post(RUTA).header("Authorization", login("usuario", "User123!"))
                        .contentType(APPLICATION_JSON).content(DATOS))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void codigoInexistenteProduceFault() {
        var service = mock(AlquilerService.class);
        when(service.porCodigo("ALQ-9999"))
                .thenThrow(new AlquilerException(AlquilerException.Motivo.NO_ENCONTRADO));
        assertThatThrownBy(() -> new ConsultaSoap(service).consultarAlquilerPorCodigo("ALQ-9999"))
                .isInstanceOf(SoapFault.class).hasMessageContaining("no encontrado");
        verify(service).porCodigo("ALQ-9999");
    }

    @Test
    void listadoFiltradoPorCuentaDelJwt() throws Exception {
        var propio = registro("ACTIVO");
        var ajeno = new Salida(7L, "ALQ-0007", "1700000007", propio.fechaInicio(), 1, "ACTIVO", 3L, "Paseo");
        when(repo.listar("usuario")).thenReturn(List.of(propio));
        when(repo.listar(null)).thenReturn(List.of(propio, ajeno));
        api.perform(get(RUTA).header("Authorization", login("usuario", "User123!")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(6));
        api.perform(get(RUTA).header("Authorization", login("admin", "Admin123!")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void impideConsultarEditarODevolverUnAlquilerAjeno() throws Exception {
        String jwt = login("usuario", "User123!");
        api.perform(get(RUTA + "/7").header("Authorization", jwt)).andExpect(status().isNotFound());
        api.perform(put(RUTA + "/7").header("Authorization", jwt).contentType(APPLICATION_JSON).content(DATOS))
                .andExpect(status().isNotFound());
        api.perform(patch("/api/v1/mis-alquileres/7/devolver").header("Authorization", jwt))
                .andExpect(status().isNotFound());
        verify(repo).porId(7, "usuario");
        verify(repo, times(2)).paraEditar(7, "usuario");
        verify(repo, never()).editar(anyLong(), any());
        verify(repo, never()).devolver(anyLong());
    }

    @Test
    void elServidorAsignaCodigoEstadoYTitularAlAlquilar() throws Exception {
        when(repo.siguienteCodigo()).thenReturn(Optional.of("ALQ-0006"));
        when(repo.existeBici(2)).thenReturn(true);
        when(repo.crear(any(), eq("usuario"))).thenReturn(6L);
        when(repo.porId(6, "usuario")).thenReturn(Optional.of(registro("ACTIVO")));
        api.perform(post("/api/v1/mis-alquileres").header("Authorization", login("usuario", "User123!"))
                        .contentType(APPLICATION_JSON).content("""
                            {"cuenta":"admin","estado":"FINALIZADO","codigo":"ALQ-4444",
                             "usuarioCedula":"0123456789","horas":2,"bicicletaId":2}
                            """))
                .andExpect(status().isCreated()).andExpect(header().string("Location", RUTA + "/6"));
        verify(repo).crear(argThat((Entrada e) -> "ACTIVO".equals(e.estado()) && "ALQ-0006".equals(e.codigo())
                && e.fechaInicio() != null), eq("usuario"));
    }

    @Test
    void devolucionSoloDeAlquilerActivo() throws Exception {
        String token = login("usuario", "User123!");
        when(repo.paraEditar(6, "usuario")).thenReturn(Optional.of(registro("ACTIVO")))
                .thenReturn(Optional.of(registro("FINALIZADO")));
        when(repo.porId(6, "usuario")).thenReturn(Optional.of(registro("FINALIZADO")));
        String url = "/api/v1/mis-alquileres/6/devolver";
        api.perform(patch(url).header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("FINALIZADO"));
        api.perform(patch(url).header("Authorization", token)).andExpect(status().isConflict());
        verify(repo).devolver(6);
    }

    @Test
    void elAdministradorUsaElPanelDeGestion() throws Exception {
        api.perform(post("/api/v1/mis-alquileres").header("Authorization", login("admin", "Admin123!"))
                        .contentType(APPLICATION_JSON).content(DATOS))
                .andExpect(status().isForbidden());
        verifyNoInteractions(repo);
    }

    private Salida registro(String estado) {
        return new Salida(6L, "ALQ-0006", "0123456789", LocalDateTime.parse("2026-12-16T09:15"),
                2, estado, 2L, "Montaña");
    }
}
