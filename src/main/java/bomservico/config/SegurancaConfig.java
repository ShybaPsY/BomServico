package bomservico.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.List;

@Configuration
public class SegurancaConfig {
    @Bean
    SecurityFilterChain regras(HttpSecurity http) throws Exception {
        return http
                // o login vai no cabecalho Authorization e nao em cookie, entao nao existe CSRF
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(h -> h.contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'self'; img-src 'self' blob:; style-src 'self'; frame-ancestors 'none'")))
                .authorizeHttpRequests(regra -> regra
                        .requestMatchers("/api/eu/**", "/api/mensagens/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/entrar", "/api/prestadores", "/api/anuncios/*/mensagens").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/anuncios/**").hasRole("PRESTADOR")
                        .requestMatchers(HttpMethod.PUT, "/api/anuncios/**").hasRole("PRESTADOR")
                        .requestMatchers(HttpMethod.GET, "/**").permitAll()
                        .requestMatchers(HttpMethod.HEAD, "/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/categorias/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o.jwt(jwt -> jwt.jwtAuthenticationConverter(token ->
                        new JwtAuthenticationToken(token,
                                List.of(new SimpleGrantedAuthority("ROLE_" + token.getClaimAsString("papel")))))))
                .build();
    }

    @Bean
    SecretKey chave(Configuracao configuracao) {
        byte[] bytes = configuracao.jwtSegredo().getBytes(StandardCharsets.UTF_8);
        if (bytes.length == 0) {
            bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
        }
        if (bytes.length < 32)
            throw new IllegalStateException("JWT_SEGREDO precisa ter pelo menos 32 caracteres");
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtDecoder leitorDeToken(SecretKey chave) {
        return NimbusJwtDecoder.withSecretKey(chave).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    JwtEncoder criadorDeToken(SecretKey chave) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chave));
    }

    @Bean
    PasswordEncoder senhas() {
        return new BCryptPasswordEncoder();
    }
}
