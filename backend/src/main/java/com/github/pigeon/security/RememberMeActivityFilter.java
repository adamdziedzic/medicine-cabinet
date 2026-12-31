package com.github.pigeon.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

final class RememberMeActivityFilter extends OncePerRequestFilter {
    private final RememberMeServices rememberMeServices;
    private final RememberMeCookiePolicy cookiePolicy;

    RememberMeActivityFilter(
            RememberMeServices rememberMeServices,
            RememberMeCookiePolicy cookiePolicy
    ) {
        this.rememberMeServices = rememberMeServices;
        this.cookiePolicy = cookiePolicy;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean authenticated = isAuthenticated(authentication);
        Long startedAt = authenticated ? cookiePolicy.startedAt(request) : null;

        if (authenticated && startedAt != null && cookiePolicy.isExpired(startedAt)) {
            var session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            SecurityContextHolder.clearContext();
            rememberMeServices.loginFail(request, response);
            cookiePolicy.clear(response);
            filterChain.doFilter(request, response);
            Authentication freshAuthentication =
                    SecurityContextHolder.getContext().getAuthentication();
            if (isAuthenticated(freshAuthentication)) {
                long freshStartedAt = cookiePolicy.now();
                cookiePolicy.refresh(request, response, freshStartedAt);
            }
            return;
        }

        if (authenticated) {
            if (startedAt == null) {
                startedAt = cookiePolicy.now();
            }
            cookiePolicy.refresh(request, response, startedAt);
            rememberMeServices.loginSuccess(request, response, authentication);
            filterChain.doFilter(request, response);
            return;
        }

        filterChain.doFilter(request, response);

        Authentication authenticatedAfterRequest =
                SecurityContextHolder.getContext().getAuthentication();
        if (isAuthenticated(authenticatedAfterRequest)) {
            cookiePolicy.refresh(request, response, cookiePolicy.now());
        }
    }

    private static boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
