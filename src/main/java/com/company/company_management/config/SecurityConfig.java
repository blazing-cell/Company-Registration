
package com.company.company_management.config;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.company.company_management.security.JwtAuthenticationFilter;
import java.util.List;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

    	http
        .cors(cors -> {})
        .csrf(csrf -> csrf.disable())
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())

.authorizeHttpRequests(auth -> auth
    .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

    // Public authentication endpoints
    .requestMatchers("/api/auth/**").permitAll()

    // Company request workflow
    .requestMatchers(
        org.springframework.http.HttpMethod.GET,
        "/api/company-requests/my"
    ).hasAnyRole("ADMIN", "USER")

    .requestMatchers(
        org.springframework.http.HttpMethod.GET,
        "/api/company-requests/pending"
    ).hasRole("ADMIN")

    .requestMatchers(
        org.springframework.http.HttpMethod.POST,
        "/api/company-requests/create"
    ).hasAnyRole("ADMIN", "USER")

    .requestMatchers(
        org.springframework.http.HttpMethod.PUT,
        "/api/company-requests/*/update",
        "/api/company-requests/*/approve",
        "/api/company-requests/*/reject"
    ).hasAnyRole("ADMIN", "USER")

    .requestMatchers(
        org.springframework.http.HttpMethod.PATCH,
        "/api/company-requests/*/status"
    ).hasAnyRole("ADMIN", "USER")

    .requestMatchers(
        org.springframework.http.HttpMethod.POST,
        "/api/company-requests/*/delete"
    ).hasAnyRole("ADMIN", "USER")

    // Existing company read operations
    .requestMatchers(
        org.springframework.http.HttpMethod.GET,
        "/api/companies/**",
        "/api/dashboard/**",
        "/api/locations/**",
        "/api/gst/**"
    ).hasAnyRole("ADMIN", "USER")

    // Existing company create endpoint: temporarily allowed here.
    // Restrict or remove it so users cannot bypass approval.
    .requestMatchers(
        org.springframework.http.HttpMethod.POST,
        "/api/companies/**"
    ).hasAnyRole("ADMIN","USER")

    .requestMatchers(
        org.springframework.http.HttpMethod.PUT,
        "/api/companies/**"
    ).hasRole("ADMIN")

    .requestMatchers(
        org.springframework.http.HttpMethod.PATCH,
        "/api/companies/**"
    ).hasRole("ADMIN")

    .requestMatchers(
        org.springframework.http.HttpMethod.DELETE,
        "/api/companies/**"
    ).hasRole("ADMIN")

    .requestMatchers("/api/admin/**").hasRole("ADMIN")

    .anyRequest().authenticated()
)

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of("http://localhost:4200")
        );

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type")
        );

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
