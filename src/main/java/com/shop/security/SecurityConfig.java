package com.shop.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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

    // VULNÉRABILITÉ: Credentials hardcodés
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String API_KEY = "sk-proj-1234567890abcdef";

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // VULNÉRABILITÉ: CSRF désactivé
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authz -> authz
                // VULNÉRABILITÉ: Tous les endpoints sont accessibles sans auth
                .requestMatchers("/**").permitAll()
                .requestMatchers("/api/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .anyRequest().permitAll()
            )
            // VULNÉRABILITÉ: Frame options désactivé (clickjacking)
            .headers(headers -> headers
                .frameOptions(frame -> frame.disable())
            )
            // VULNÉRABILITÉ: HTTP Basic avec credentials faibles
            .httpBasic(basic -> {})
            .formLogin(form -> {});

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // VULNÉRABILITÉ: Mots de passe en dur
        UserDetails admin = User.builder()
                .username(ADMIN_USER)
                .password(passwordEncoder().encode(ADMIN_PASSWORD))
                .roles("ADMIN", "USER")
                .build();

        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder().encode("user123"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // CODE SMELL: BCrypt avec force par défaut (10)
        // Idéalement devrait être 12+
        return new BCryptPasswordEncoder();
    }

    // VULNÉRABILITÉ: Méthode exposant la clé API
    public String getApiKey() {
        return API_KEY;
    }
}
