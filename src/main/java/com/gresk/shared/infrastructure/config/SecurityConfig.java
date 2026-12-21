package com.gresk.shared.infrastructure.config;

import com.gresk.shared.infrastructure.security.JwtAuthenticationFilter;
import com.gresk.shared.infrastructure.security.ProblemSecurityHandler;
import com.gresk.shared.infrastructure.web.TraceId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.stream.Stream;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ProblemSecurityHandler problemSecurityHandler;
    private final List<String> allowedOrigins;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            ProblemSecurityHandler problemSecurityHandler,
            @Value("${gresk.cors.allowed-origins}") List<String> allowedOrigins) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.problemSecurityHandler = problemSecurityHandler;
        this.allowedOrigins = allowedOrigins;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(problemSecurityHandler)
                        .accessDeniedHandler(problemSecurityHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/actuator/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        // Gmail: push de Pub/Sub (token compartido) y callback OAuth (state anti-CSRF)
                        .requestMatchers("/api/v1/email/gmail/webhook").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/email/gmail/callback").permitAll()
                        // Calendar sync: callbacks OAuth (state anti-CSRF) y webhooks push de Google/Outlook
                        // (verificados por clientStateSecret propio de cada cuenta, no un token compartido)
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/agenda/calendar-sync/*/callback").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/v1/agenda/calendar-sync/webhook/**").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/events").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/events/last-minute").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/events/{id}").permitAll()
                        // Tendencias: crónicas publicadas y fichas de datos propios son públicas;
                        // /api/v1/tendencias/admin/** queda fuera a propósito (requiere ADMIN)
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/tendencias/chronicles").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/tendencias/artists/**").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/tendencias/venues/**").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/tendencias/genres/**").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/tendencias/events/**").permitAll()
                        // Carta compartible del ADN Musical: pensada para abrirse fuera de la
                        // app (Instagram Stories, etc.) — el token es opaco, no expone al usuario
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/music-dna/cards/*").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/v1/music-dna/cards/*/shares").permitAll()
                        // Enlaces compartidos de contratos y riders: se abren sin cuenta; el token es la llave
                        .requestMatchers(org.springframework.http.HttpMethod.GET,
                                "/api/v1/contracts/public/*",
                                "/api/v1/riders/*/public/*").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Patrones fijos (desarrollo y despliegues de Vercel) más los de GRESK_CORS_ALLOWED_ORIGINS
        config.setAllowedOriginPatterns(Stream.concat(
                Stream.of("http://localhost:*", "https://*.vercel.app"),
                allowedOrigins.stream()
        ).distinct().toList());

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization", "Content-Type", "X-Total-Count", TraceId.HEADER));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
