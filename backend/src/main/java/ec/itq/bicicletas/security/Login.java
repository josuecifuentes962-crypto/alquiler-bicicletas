package ec.itq.bicicletas.security;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@RestController
public class Login {
    public record Credenciales(
            @NotBlank(message = "Ingresa tu usuario.") @Size(max = 100) String username,
            @NotBlank(message = "Ingresa tu contraseña.") @Size(max = 72) String password) {}

    public record Sesion(String token, String username, String role, Instant expiresAt) {}

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwt;

    public Login(AuthenticationManager authenticationManager, JwtEncoder jwt) {
        this.authenticationManager = authenticationManager;
        this.jwt = jwt;
    }

    @PostMapping("/api/auth/login")
    public Sesion login(@Valid @RequestBody Credenciales credenciales) {
        var auth = authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                credenciales.username().trim(), credenciales.password()));
        String rol = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        Instant ahora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Instant fin = ahora.plus(1, ChronoUnit.HOURS);
        var claims = JwtClaimsSet.builder()
                .subject(auth.getName())
                .issuedAt(ahora)
                .expiresAt(fin)
                .claim("scope", rol)
                .build();
        var cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        var token = jwt.encode(JwtEncoderParameters.from(cabecera, claims));
        return new Sesion(token.getTokenValue(), auth.getName(), rol, fin);
    }
}
