package ec.itq.bicicletas.dto;
import jakarta.validation.constraints.*; import java.time.LocalDateTime;
public record Entrada(@NotBlank @Pattern(regexp="ALQ-[0-9]{4}") String codigo,@NotBlank @Pattern(regexp="[0-9]{10}") String usuarioCedula,@NotNull LocalDateTime fechaInicio,@NotNull @Min(1) @Max(12) Integer horas,@NotBlank @Pattern(regexp="ACTIVO|FINALIZADO") String estado,@NotNull @Positive Long bicicletaId) {}
