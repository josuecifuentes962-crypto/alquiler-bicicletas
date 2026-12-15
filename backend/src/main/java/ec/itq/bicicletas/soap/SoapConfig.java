package ec.itq.bicicletas.soap;

import ec.itq.bicicletas.service.AlquilerService;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SoapConfig {
    @Bean
    Endpoint alquilerEndpoint(Bus bus, AlquilerService service) {
        EndpointImpl endpoint = new EndpointImpl(bus, new ConsultaSoap(service));
        endpoint.publish("/alquileres");
        return endpoint;
    }
}
