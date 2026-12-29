package com.smartsagar.backend.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {
    @Bean BCryptPasswordEncoder passwords() { return new BCryptPasswordEncoder(11); }

    @Bean SecretKey signingKey(@Value("${smartsagar.secret}") String secret) {
        if (secret.length()<32) throw new IllegalStateException("Set a random JWT_SECRET of at least 32 characters");
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256");
    }

    @Bean JwtEncoder encoder(SecretKey key) { return new NimbusJwtEncoder(new ImmutableSecret<>(key)); }

    @Bean JwtDecoder decoder(SecretKey key, JdbcClient db) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).build();
        var standard = JwtValidators.createDefaultWithIssuer("smart-sagar");
        decoder.setJwtValidator(jwt -> {
            var result = standard.validate(jwt);
            if (result.hasErrors()) return result;
            boolean active = db.sql("""
                    select exists(select 1 from sessions s join accounts a on a.id=s.account_id
                    where s.token_hash=? and a.id=? and a.role=? and s.expires_at>now())
                    """).params(jwt.getId(),Long.parseLong(jwt.getSubject()),jwt.getClaimAsString("role"))
                    .query(Boolean.class).single();
            return active ? result : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        });
        return decoder;
    }

    @Bean SecurityFilterChain api(HttpSecurity http, @Value("${management.server.port:-1}") int managementPort) throws Exception {
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("role");
        roles.setAuthorityPrefix("ROLE_");
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        // Bearer tokens and JSON refresh requests only. No ambient cookie credentials.
        return http.csrf(c -> c.disable()).cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(r -> r
                    .requestMatchers("/actuator/health/**").permitAll()
                    .requestMatchers(req -> managementPort>0 && req.getLocalPort()==managementPort &&
                            "/actuator/prometheus".equals(req.getRequestURI())).permitAll()
                    .requestMatchers("/actuator/**","/api/admin/**").hasRole("ADMIN")
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/api/research/**").hasAnyRole("ADMIN","RESEARCHER")
                    .requestMatchers("/api/operator/**").hasAnyRole("ADMIN","OPERATOR")
                    .requestMatchers("/api/vessels/**","/api/incidents/**","/api/sos/start").authenticated()
                    .requestMatchers(HttpMethod.GET, "/**").permitAll()
                    .requestMatchers(HttpMethod.POST,"/api/fish/predict").permitAll()
                    .anyRequest().denyAll())
                .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(converter))).build();
    }
}
