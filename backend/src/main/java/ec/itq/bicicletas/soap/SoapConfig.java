package ec.itq.bicicletas.soap;
import org.springframework.context.annotation.*; import org.apache.cxf.Bus; import org.apache.cxf.jaxws.EndpointImpl; import jakarta.xml.ws.Endpoint; import ec.itq.bicicletas.service.AlquilerService;
@Configuration public class SoapConfig {@Bean Endpoint alquilerEndpoint(Bus bus,AlquilerService service){EndpointImpl e=new EndpointImpl(bus,new ConsultaSoap(service));e.publish("/alquileres");return e;}}
