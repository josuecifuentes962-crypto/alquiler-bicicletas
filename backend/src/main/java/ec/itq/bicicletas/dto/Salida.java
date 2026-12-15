package ec.itq.bicicletas.dto;

import java.time.LocalDateTime;

public record Salida(
        Long id, String codigo, String usuarioCedula, LocalDateTime fechaInicio,
        Integer horas, String estado, Long bicicletaId, String modelo) {}
