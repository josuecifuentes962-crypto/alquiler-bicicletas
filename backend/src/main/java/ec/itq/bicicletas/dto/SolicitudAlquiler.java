package ec.itq.bicicletas.dto;

import jakarta.validation.constraints.*;

public record SolicitudAlquiler(
        @NotBlank(message = "Ingresa la cédula.")
        @Pattern(regexp = "[0-9]{10}", message = "La cédula debe tener 10 dígitos.")
        String usuarioCedula,

        @NotNull(message = "Ingresa las horas.")
        @Min(value = 1, message = "El mínimo es 1 hora.")
        @Max(value = 12, message = "El máximo es 12 horas.")
        Integer horas,

        @NotNull(message = "Selecciona una bicicleta.")
        @Positive(message = "Selecciona una bicicleta válida.")
        Long bicicletaId) {}
