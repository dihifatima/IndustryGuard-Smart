package com.example.springcloud.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    // Rôles Keycloak (realm roles)
    private static final String ADMIN = "ADMIN";
    private static final String MANAGER = "MAINTENANCE_MANAGER";
    private static final String TECHNICIAN = "TECHNICIAN";

    private final String jwkSetUri;
    private final String allowedOrigins;

    public SecurityConfig(@Value("${app.jwk-set-uri}") String jwkSetUri,
                          @Value("${app.cors.allowed-origins:http://localhost:4200}") String allowedOrigins) {
        this.jwkSetUri = jwkSetUri;
        this.allowedOrigins = allowedOrigins;
    }


    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
                .cors(Customizer.withDefaults())
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(ex -> ex
                        // Pré-requêtes CORS, endpoints publics et documentation Swagger / OpenAPI
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()
                        .pathMatchers(
                                "/api/public",
                                "/actuator/health/**",
                                "/actuator/prometheus",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/webjars/**",
                                "/equipment-service/v3/api-docs",
                                "/equipment-service/api-docs",
                                "/*/v3/api-docs"
                        ).permitAll()

                        // Équipements et capteurs : lecture pour tous, écriture ADMIN + MANAGER
                        .pathMatchers(HttpMethod.GET, "/api/equipment/**", "/api/sensors/**")
                        .hasAnyRole(ADMIN, MANAGER, TECHNICIAN)
                        .pathMatchers("/api/equipment/**", "/api/sensors/**")
                        .hasAnyRole(ADMIN, MANAGER)

                        // Télémétrie : consultation pour tous, import CSV ADMIN + MANAGER
                        .pathMatchers(HttpMethod.GET, "/api/telemetry/**")
                        .hasAnyRole(ADMIN, MANAGER, TECHNICIAN)
                        .pathMatchers("/api/telemetry/**")
                        .hasAnyRole(ADMIN, MANAGER)

                        // Anomalies : consultation pour tous, lancer une analyse ADMIN + MANAGER
                        .pathMatchers(HttpMethod.GET, "/api/anomalies/**")
                        .hasAnyRole(ADMIN, MANAGER, TECHNICIAN)
                        .pathMatchers("/api/anomalies/**")
                        .hasAnyRole(ADMIN, MANAGER)

                        // Alertes : consultation pour tous, acquitter/escalader/clôturer ADMIN + MANAGER
                        .pathMatchers(HttpMethod.GET, "/api/alerts/**")
                        .hasAnyRole(ADMIN, MANAGER, TECHNICIAN)
                        .pathMatchers("/api/alerts/**")
                        .hasAnyRole(ADMIN, MANAGER)

                        // Interventions : planifier/assigner/annuler ADMIN + MANAGER, exécuter/terminer ADMIN + MANAGER + TECHNICIAN
                        .pathMatchers(HttpMethod.GET, "/api/interventions/**")
                        .hasAnyRole(ADMIN, MANAGER, TECHNICIAN)
                        .pathMatchers(HttpMethod.POST, "/api/interventions/**")
                        .hasAnyRole(ADMIN, MANAGER)
                        .pathMatchers(HttpMethod.PUT, "/api/interventions/**")
                        .hasAnyRole(ADMIN, MANAGER)
                        .pathMatchers(HttpMethod.PATCH, "/api/interventions/*/cancel")
                        .hasAnyRole(ADMIN, MANAGER)
                        .pathMatchers("/api/interventions/**")
                        .hasAnyRole(ADMIN, MANAGER, TECHNICIAN)

                        // Service IA : lecture pour tous, prédiction/comparaison ADMIN + MANAGER
                        .pathMatchers(HttpMethod.GET, "/ai/**")
                        .hasAnyRole(ADMIN, MANAGER, TECHNICIAN)
                        .pathMatchers("/ai/**")
                        .hasAnyRole(ADMIN, MANAGER)

                        // Utilisateurs : profil pour tout utilisateur connecté,
                        // liste des techniciens ADMIN + MANAGER, tout le reste ADMIN
                        .pathMatchers(HttpMethod.GET, "/api/users/me")
                        .authenticated()
                        .pathMatchers(HttpMethod.GET, "/api/users/technicians")
                        .hasAnyRole(ADMIN, MANAGER)
                        .pathMatchers("/api/users/**")
                        .hasRole(ADMIN)

                        // Tout le reste : utilisateur authentifié
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(grantedAuthoritiesExtractor()))
                );

        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins.split(",")));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        return NimbusReactiveJwtDecoder.withJwkSetUri(jwkSetUri).build();
    }

    @Bean
    public Converter<Jwt, Mono<JwtAuthenticationToken>> grantedAuthoritiesExtractor() {
        return new Converter<Jwt, Mono<JwtAuthenticationToken>>() {
            @Override
            @SuppressWarnings("unchecked")
            public Mono<JwtAuthenticationToken> convert(Jwt jwt) {
                Collection<GrantedAuthority> authorities = new ArrayList<>();

                // Rôles du realm
                Map<String, Object> realmAccess = jwt.getClaim("realm_access");
                if (realmAccess != null && realmAccess.containsKey("roles")) {
                    List<String> roles = (List<String>) realmAccess.get("roles");
                    authorities.addAll(roles.stream()
                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                            .toList());
                }

                // Rôles des clients
                Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
                if (resourceAccess != null) {
                    resourceAccess.forEach((resource, access) -> {
                        if (access instanceof Map) {
                            Map<String, Object> clientRoles = (Map<String, Object>) access;
                            if (clientRoles.containsKey("roles")) {
                                List<String> roles = (List<String>) clientRoles.get("roles");
                                authorities.addAll(roles.stream()
                                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                                        .toList());
                            }
                        }
                    });
                }
                return Mono.just(new JwtAuthenticationToken(jwt, authorities));
            }
        };
    }
}