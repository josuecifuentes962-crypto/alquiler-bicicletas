package ec.itq.bicicletas.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import ec.itq.bicicletas.controller.ApiError;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class Seguridad {
    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService usuarios(BCryptPasswordEncoder encoder,
                                @Value("${app.admin.password}") String admin,
                                @Value("${app.user.password}") String usuario) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password(encoder.encode(admin)).roles("ADMIN").build(),
                User.withUsername("usuario").password(encoder.encode(usuario)).roles("USER").build());
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    SecretKey clave(@Value("${app.jwt.secret}") String secret) throws NoSuchAlgorithmException {
        if (secret.isBlank()) {
            KeyGenerator generator = KeyGenerator.getInstance("HmacSHA256");
            generator.init(256);
            return generator.generateKey();
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET debe tener al menos 32 bytes.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey clave) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(clave));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey clave) {
        var decoder = NimbusJwtDecoder.withSecretKey(clave).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(new JwtTimestampValidator(Duration.ZERO));
        return decoder;
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http, ObjectMapper json) throws Exception {
        AuthenticationEntryPoint noAutenticado = (req, res, ex) -> {
            res.setHeader("WWW-Authenticate", "Bearer");
            escribirError(res, json, new ApiError(401, "Inicia sesión con un token válido."));
        };
        AccessDeniedHandler sinPermiso = (req, res, ex) ->
                escribirError(res, json, new ApiError(403, "Tu cuenta no tiene permiso para esta operación."));

        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(new AntPathRequestMatcher("/api/auth/login", "POST")).permitAll()
                        .requestMatchers(req -> "GET".equals(req.getMethod())
                                && "/soap/alquileres".equals(req.getRequestURI())
                                && (req.getParameter("wsdl") != null || req.getParameter("xsd") != null)).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/v1/alquileres/**", "DELETE"))
                                .hasAuthority("SCOPE_ADMIN")
                        .requestMatchers(new AntPathRequestMatcher("/api/v1/mis-alquileres/**"))
                                .hasAuthority("SCOPE_USER")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o.jwt(withDefaults())
                        .authenticationEntryPoint(noAutenticado).accessDeniedHandler(sinPermiso))
                .exceptionHandling(e -> e.authenticationEntryPoint(noAutenticado).accessDeniedHandler(sinPermiso))
                .build();
    }

    private static void escribirError(HttpServletResponse res, ObjectMapper json, ApiError error) throws IOException {
        res.setStatus(error.status());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        json.writeValue(res.getOutputStream(), error);
    }
}
