package ec.itq.bicicletas.dto;

import java.math.BigDecimal;

public record Bicicleta(Long id, String codigo, String modelo, BigDecimal tarifaHora, boolean disponible) {}
