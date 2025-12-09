package com.example.billpro.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // Tu gardes ton bean pour hacher les mots de passe (utile plus tard)
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // NOUVEAU : cette méthode désactive la sécurité pour tester
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())                    // Désactive CSRF (normal pour API REST)
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()                    // TOUT EST ACCESSIBLE SANS LOGIN
                )
                .formLogin(form -> form.disable())               // Désactive la page /login
                .httpBasic(basic -> basic.disable());            // Désactive aussi le popup basic auth

        return http.build();
    }
}