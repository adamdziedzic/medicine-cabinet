package com.github.pigeon.security;

import jakarta.servlet.SessionCookieConfig;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.RememberMeAuthenticationFilter;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
class WebSecurityConfiguration {

    @Bean
    SecurityFilterChain localSecurityFilterChain(
            HttpSecurity http,
            Environment environment,
            RememberMeServices rememberMeServices,
            RememberMeCookiePolicy rememberMeCookiePolicy,
            @Value("${pillstack.remember-me.key:dev-only-key}") String rememberMeKey
    ) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable);
        http.rememberMe(rememberMe -> rememberMe
                .key(rememberMeKey)
                .rememberMeServices(rememberMeServices)
        );
        http.logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/api/auth/logout", "POST"))
                .addLogoutHandler(rememberMeCookiePolicy)
                .logoutSuccessHandler((request, response, authentication) ->
                        response.setStatus(HttpServletResponse.SC_OK))
        );
        http.addFilterAfter(
                new RememberMeActivityFilter(rememberMeServices, rememberMeCookiePolicy),
                RememberMeAuthenticationFilter.class
        );
        if (environment.matchesProfiles("dev")) {
            http.authorizeHttpRequests(authorizeHttpRequests -> authorizeHttpRequests
                    .anyRequest().permitAll()
            );
        } else {
            http.authorizeHttpRequests(authorizeHttpRequests -> authorizeHttpRequests
                    .requestMatchers("/api/auth/login").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/auth/logout").permitAll()
                    .requestMatchers("/api/**").authenticated()
                    .requestMatchers("/", "/login", "/auth/verify", "/slot/**", "/audit-log").permitAll()
                    .anyRequest().permitAll()
            );
            if (environment.matchesProfiles("default")) {
                http.formLogin(Customizer.withDefaults());
            } else if (environment.matchesProfiles("prod")) {
                // Session-based auth for password login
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
    ServletContextInitializer sessionCookieInitializer(
            @Value("${pillstack.cookies.secure:false}") boolean secureCookies
    ) {
        return servletContext -> {
            SessionCookieConfig cookie = servletContext.getSessionCookieConfig();
            cookie.setHttpOnly(true);
            cookie.setSecure(secureCookies);
            cookie.setAttribute("SameSite", "Lax");
        };
    }

    @Bean
    RememberMeServices rememberMeServices(
            @Value("${pillstack.remember-me.key:dev-only-key}") String rememberMeKey,
            @Value("${pillstack.cookies.secure:false}") boolean secureCookies
    ) {
        UserDetailsService userDetailsService = username -> User.withUsername(username)
                .password(username)
                .roles("USER")
                .build();
        TokenBasedRememberMeServices services = new TokenBasedRememberMeServices(rememberMeKey, userDetailsService);
        services.setAlwaysRemember(true);
        services.setTokenValiditySeconds(30 * 24 * 60 * 60);
        services.setCookieCustomizer(cookie -> {
            cookie.setSecure(secureCookies);
            cookie.setAttribute("SameSite", "Lax");
        });
        return services;
    }

    @Bean
    RememberMeCookiePolicy rememberMeCookiePolicy(
            @Value("${pillstack.remember-me.key:dev-only-key}") String rememberMeKey,
            @Value("${pillstack.cookies.secure:false}") boolean secureCookies
    ) {
        return new RememberMeCookiePolicy(
                rememberMeKey,
                secureCookies,
                RememberMeCookiePolicy.MAX_LIFETIME_SECONDS
        );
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
