package ec.itq.bicicletas.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record Entrada(
        @NotBlank(message = "Ingresa el código.")
        @Pattern(regexp = "ALQ-[0-9]{4}", message = "Usa el formato ALQ-0001.")
        String codigo,

        @NotBlank(message = "Ingresa la cédula.")
        @Pattern(regexp = "[0-9]{10}", message = "La cédula debe tener 10 dígitos.")
        String usuarioCedula,

        @NotNull(message = "Selecciona la fecha y hora de inicio.")
        LocalDateTime fechaInicio,

        @NotNull(message = "Ingresa las horas.")
        @Min(value = 1, message = "El mínimo es 1 hora.")
        @Max(value = 12, message = "El máximo es 12 horas.")
        Integer horas,

        @NotBlank(message = "Selecciona el estado.")
        @Pattern(regexp = "ACTIVO|FINALIZADO", message = "Elige ACTIVO o FINALIZADO.")
        String estado,

        @NotNull(message = "Selecciona una bicicleta.")
        @Positive(message = "Selecciona una bicicleta válida.")
        Long bicicletaId) {}
