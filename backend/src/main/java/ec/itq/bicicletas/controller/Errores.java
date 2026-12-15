package ec.itq.bicicletas.controller;

import com.fasterxml.jackson.databind.JsonMappingException;
import ec.itq.bicicletas.service.AlquilerException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class Errores {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validacion(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> campos.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new ApiError(400, "Revisa los campos indicados.", campos));
    }

    @ExceptionHandler(AlquilerException.class)
    public ResponseEntity<ApiError> negocio(AlquilerException ex) {
        int status = switch (ex.motivo()) {
            case NO_ENCONTRADO -> 404;
            case SIN_PERMISO -> 403;
            case BICICLETA_INEXISTENTE -> 400;
            case BICICLETA_OCUPADA, CODIGO_DUPLICADO, SIN_CODIGOS, YA_FINALIZADO -> 409;
        };
        Map<String, String> campos = ex.campo() == null ? Map.of() : Map.of(ex.campo(), ex.getMessage());
        return ResponseEntity.status(status).body(new ApiError(status, ex.getMessage(), campos));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> conflicto() {
        return ResponseEntity.status(409).body(new ApiError(409,
                "No se pudo guardar el alquiler. Revisa el código y la disponibilidad de la bicicleta."));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> formato(HttpMessageNotReadableException ex) {
        if (ex.getCause() instanceof JsonMappingException json && !json.getPath().isEmpty()) {
            String campo = json.getPath().get(0).getFieldName();
            if (campo != null) {
                String mensaje = switch (campo) {
                    case "fechaInicio" -> "Ingresa una fecha y hora válidas.";
                    case "horas" -> "Ingresa un número entero de 1 a 12.";
                    case "bicicletaId" -> "Selecciona una bicicleta válida.";
                    default -> "Formato inválido.";
                };
                return ResponseEntity.badRequest().body(new ApiError(400, mensaje, Map.of(campo, mensaje)));
            }
        }
        return ResponseEntity.badRequest().body(new ApiError(400, "El cuerpo JSON es inválido."));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> idInvalido() {
        return ResponseEntity.badRequest().body(new ApiError(400, "El identificador debe ser un entero."));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> credenciales() {
        return ResponseEntity.status(401).body(new ApiError(401, "Usuario o contraseña incorrectos."));
    }
}
