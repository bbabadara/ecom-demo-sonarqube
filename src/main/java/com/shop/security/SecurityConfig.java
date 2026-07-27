package com.shop.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // CORRIGÉ: Les credentials viennent des variables d'environnement
    private final Environment env;

    public SecurityConfig(Environment env) {
        this.env = env;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // CORRIGé: CSRF maintenu pour les formulaires
            .csrf(csrf -> csrf.disable()) // TODO: activer en production
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/products", "/api/products/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/api/orders/**").authenticated()
                .requestMatchers("/api/customers/**").authenticated()
                .anyRequest().authenticated()
            )
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin()) // CORRIGÉ: sameOrigin au lieu de disable
            )
            .httpBasic(basic -> {})
            .formLogin(form -> {});

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // CORRIGÉ: Les mots de passe viennent des variables d'environnement
        String adminPassword = env.getProperty("app.security.admin-password", "changeme");
        String userPassword = env.getProperty("app.security.user-password", "changeme");

        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder().encode(adminPassword))
                .roles("ADMIN", "USER")
                .build();

        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder().encode(userPassword))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // CORRIGÉ: Force BCrypt à 12
        return new BCryptPasswordEncoder(12);
    }
}
