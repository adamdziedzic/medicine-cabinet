package com.github.pigeon.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
class WebSecurityConfiguration {

    @Bean
    SecurityFilterChain localSecurityFilterChain(HttpSecurity http, Environment environment) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable);
        if (environment.matchesProfiles("dev")) {
            http.authorizeHttpRequests(authorizeHttpRequests -> authorizeHttpRequests
                    .anyRequest().permitAll()
            );
        } else {
            http.authorizeHttpRequests(authorizeHttpRequests -> authorizeHttpRequests
                    .requestMatchers("/api/auth/login", "/api/auth/verify").permitAll()
                    .requestMatchers("/api/**").authenticated()
                    .requestMatchers("/", "/login", "/auth/verify", "/slot/**", "/audit-log").permitAll()
                    .anyRequest().permitAll()
            );
            if (environment.matchesProfiles("default")) {
                http.formLogin(Customizer.withDefaults());
            } else if (environment.matchesProfiles("prod")) {
                // Session-based auth for magic link flow
                http.sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                );
            } else {
                http.sessionManagement(httpSecuritySessionManagementConfigurer ->
                        httpSecuritySessionManagementConfigurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );
                http.oauth2ResourceServer((oauth2) -> oauth2.jwt(Customizer.withDefaults()));
            }
        }
        return http.build();
    }

    @Bean
    @Profile("default")
    UserDetailsService users() {
        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        UserDetails user = User.builder()
                .username("admin")
                .password("password")
                .passwordEncoder(encoder::encode)
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(user);
    }
}
