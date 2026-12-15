package ec.itq.bicicletas.soap;

import ec.itq.bicicletas.dto.Salida;
import ec.itq.bicicletas.service.AlquilerException;
import ec.itq.bicicletas.service.AlquilerService;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import org.apache.cxf.binding.soap.SoapFault;

@WebService(targetNamespace = "urn:bicicletas", serviceName = "AlquilerSoap")
public class ConsultaSoap {
    private final AlquilerService service;

    public ConsultaSoap(AlquilerService service) {
        this.service = service;
    }

    @WebMethod
    public Datos consultarAlquilerPorCodigo(@WebParam(name = "codigo") String codigo) {
        try {
            return new Datos(service.porCodigo(codigo));
        } catch (AlquilerException ex) {
            throw new SoapFault("Código de alquiler no encontrado.", SoapFault.FAULT_CODE_CLIENT);
        }
    }

    public static class Datos {
        public long id;
        public String codigo;
        public String usuarioCedula;
        public String fechaInicio;
        public int horas;
        public String estado;
        public long bicicletaId;
        public String modelo;

        public Datos() {}

        Datos(Salida alquiler) {
            id = alquiler.id();
            codigo = alquiler.codigo();
            usuarioCedula = alquiler.usuarioCedula();
            fechaInicio = alquiler.fechaInicio().toString();
            horas = alquiler.horas();
            estado = alquiler.estado();
            bicicletaId = alquiler.bicicletaId();
            modelo = alquiler.modelo();
        }
    }
}
