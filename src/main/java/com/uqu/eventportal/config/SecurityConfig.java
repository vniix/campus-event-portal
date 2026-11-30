package com.uqu.eventportal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Owner: Lana Asim — Authentication (session login) + Role-based authorization.
 * Login:  POST /api/auth/login  (form fields: email, password)
 * Logout: POST /api/auth/logout
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // NOTE for report: CSRF disabled to keep the REST API simple for this course project.
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // public pages and static files
                .requestMatchers("/", "/*.html", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                // coordinator only
                .requestMatchers("/api/workshops/mine").hasRole("COORDINATOR")
                .requestMatchers(HttpMethod.GET, "/api/workshops/**").permitAll()
                .requestMatchers("/api/workshops/**", "/api/check-in/**", "/api/reports/**").hasRole("COORDINATOR")
                // student only
                .requestMatchers("/api/bookings/**").hasRole("STUDENT")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginProcessingUrl("/api/auth/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler((req, res, auth) -> {
                    String role = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
                    res.setStatus(200);
                    res.setContentType("application/json");
                    res.getWriter().write("{\"role\":\"" + role + "\"}");
                })
                .failureHandler((req, res, ex) -> res.sendError(401, "Invalid email or password"))
            )
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler((req, res, auth) -> res.setStatus(200))
            )
            // return 401 JSON instead of redirecting to a login page
            .exceptionHandling(ex -> ex.authenticationEntryPoint((req, res, e) -> res.sendError(401, "Please log in")));
        return http.build();
    }
}
