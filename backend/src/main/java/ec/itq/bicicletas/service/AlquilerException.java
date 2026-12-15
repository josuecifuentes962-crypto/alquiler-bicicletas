package ec.itq.bicicletas.service;

public class AlquilerException extends RuntimeException {
    public enum Motivo {
        NO_ENCONTRADO("No se encontró el alquiler.", null),
        SIN_CODIGOS("No quedan códigos de alquiler disponibles.", null),
        YA_FINALIZADO("El alquiler ya se ha finalizado.", null),
        SIN_PERMISO("Esta acción requiere permisos de administrador.", null),
        BICICLETA_INEXISTENTE("La bicicleta seleccionada no existe.", "bicicletaId"),
        BICICLETA_OCUPADA("La bicicleta ya tiene un alquiler activo.", "bicicletaId"),
        CODIGO_DUPLICADO("Ya existe un alquiler con ese código.", "codigo");

        private final String mensaje;
        private final String campo;

        Motivo(String mensaje, String campo) {
            this.mensaje = mensaje;
            this.campo = campo;
        }
    }

    private final Motivo motivo;

    public AlquilerException(Motivo motivo) {
        super(motivo.mensaje);
        this.motivo = motivo;
    }

    public Motivo motivo() {
        return motivo;
    }

    public String campo() {
        return motivo.campo;
    }
}
