package ec.itq.bicicletas.security;

import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CuentaActual {
    /** Solo un JWT de administrador permite consultar todos los alquileres. */
    public String filtroAlquileres() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            if (auth.getAuthorities().contains(new SimpleGrantedAuthority("SCOPE_ADMIN"))) {
                return null;
            }
            if (auth.getAuthorities().contains(new SimpleGrantedAuthority("SCOPE_USER"))
                    && auth.getName() != null && !auth.getName().isBlank()) {
                return auth.getName();
            }
        }
        throw new InsufficientAuthenticationException("Se requiere una cuenta válida.");
    }
}
