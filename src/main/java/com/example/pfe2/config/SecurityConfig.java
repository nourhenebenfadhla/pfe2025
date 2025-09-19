package com.example.pfe2.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/templates", "/images/**", "/css/**", "/login", "/register", "/login/**", "/verify-code", "/auth/**").permitAll()
                        .requestMatchers("/admin/comptes/**").hasRole("ADMIN")
                        .requestMatchers("/user/**").hasRole("USER")
                        .requestMatchers("/rh/employees/list").hasAnyRole("RH", "ADMIN")
                        .requestMatchers("/rh/employees/add").hasAnyRole("RH","ADMIN")
                        .requestMatchers("/rh/employees/edit/**", "/rh/employees/delete/**").hasAnyRole("RH", "ADMIN")
                        .requestMatchers("/redacteur/**").hasRole("REDACTEUR")
                        .requestMatchers("/admin-pki/**").hasRole("ADMINSTRATEUR_PKI")
                        .requestMatchers("/verificateur/**").hasAnyRole("VERIFICATEUR", "REDACTEUR", "SUPER_VERIFICATEUR", "COLLATEUR")
                        .requestMatchers("/collateur/**").hasRole("COLLATEUR")
                        .requestMatchers("/super-verificateur/**").hasRole("SUPER_VERIFICATEUR")
                        .requestMatchers("/directeur-regional/**").hasRole("DIRECTEUR_REGIONAL")
                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .failureUrl("/login?error")
                        .permitAll()
                        .successHandler((request, response, authentication) -> {
                            if (authentication.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_ADMINSTRATEUR_PKI"))) {
                                response.sendRedirect("/admin-pki/dashboard");
                            } else if (authentication.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_RH"))) {
                                response.sendRedirect("/rh/dashboard");
                            } else if (authentication.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN"))) {
                                response.sendRedirect("/admin/dashboard");
                            } else if (authentication.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_USER"))) {
                                response.sendRedirect("/user/dashboard");
                            } else if (authentication.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_REDACTEUR"))) {
                                response.sendRedirect("/redacteur/dashboard");
                            } else if (authentication.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_VERIFICATEUR"))) {
                                response.sendRedirect("/verificateur/dashboard");
                            } else if (authentication.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_COLLATEUR"))) {
                                response.sendRedirect("/collateur/dashboard");
                            } else if (authentication.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_SUPER_VERIFICATEUR"))) {
                                response.sendRedirect("/super-verificateur/dashboard");
                            } else if (authentication.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_DIRECTEUR_REGIONAL"))) {
                                response.sendRedirect("/directeur/dashboard");
                            } else {
                                response.sendRedirect("/login?error=unknown-role");
                            }
                        })
                )
                .logout(logout -> logout.logoutUrl("/logout").permitAll())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authManager(HttpSecurity http) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder())
                .and()
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:8082", "https://app-backend.com"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
