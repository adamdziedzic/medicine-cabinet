package com.github.pigeon.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

final class RememberMeCookiePolicy implements LogoutHandler {
    static final String COOKIE_NAME = "pillstack-auth-start";
    static final String SESSION_ATTRIBUTE = RememberMeCookiePolicy.class.getName() + ".startedAt";
    static final long IDLE_TIMEOUT_SECONDS = 30L * 24 * 60 * 60;
    static final long MAX_LIFETIME_SECONDS = 180L * 24 * 60 * 60;

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String COOKIE_PAYLOAD_PREFIX = "pillstack-auth-start:";

    private final byte[] signingKey;
    private final boolean secureCookies;
    private final long maxLifetimeSeconds;
    private final java.time.Clock clock;

    RememberMeCookiePolicy(String signingKey, boolean secureCookies, long maxLifetimeSeconds) {
        this(signingKey, secureCookies, maxLifetimeSeconds, java.time.Clock.systemUTC());
    }

    RememberMeCookiePolicy(
            String signingKey,
            boolean secureCookies,
            long maxLifetimeSeconds,
            java.time.Clock clock
    ) {
        this.signingKey = signingKey.getBytes(StandardCharsets.UTF_8);
        this.secureCookies = secureCookies;
        this.maxLifetimeSeconds = maxLifetimeSeconds;
        this.clock = clock;
    }

    Long startedAt(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object value = session.getAttribute(SESSION_ATTRIBUTE);
            if (value instanceof Number number) {
                return number.longValue();
            }
        }

        Cookie cookie = findCookie(request, COOKIE_NAME);
        return cookie == null ? null : decode(cookie.getValue());
    }

    long now() {
        return clock.instant().getEpochSecond();
    }

    boolean isExpired(long startedAt) {
        return startedAt < 0 || now() - startedAt >= maxLifetimeSeconds;
    }

    void refresh(HttpServletRequest request, HttpServletResponse response, long startedAt) {
        request.getSession(true).setAttribute(SESSION_ATTRIBUTE, startedAt);
        response.addCookie(createAbsoluteExpiryCookie(startedAt));
    }

    Cookie createAbsoluteExpiryCookie(long startedAt) {
        Cookie cookie = new Cookie(COOKIE_NAME, encode(startedAt));
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookies);
        cookie.setPath("/");
        cookie.setAttribute("SameSite", "Lax");
        cookie.setMaxAge((int) Math.max(
                0,
                maxLifetimeSeconds + IDLE_TIMEOUT_SECONDS - (now() - startedAt)
        ));
        return cookie;
    }

    void clear(HttpServletResponse response) {
        Cookie cookie = new Cookie(COOKIE_NAME, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookies);
        cookie.setPath("/");
        cookie.setAttribute("SameSite", "Lax");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    @Override
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(SESSION_ATTRIBUTE);
        }
        clear(response);
    }

    private String encode(long startedAt) {
        String timestamp = Long.toString(startedAt);
        return timestamp + "." + sign(timestamp);
    }

    private Long decode(String value) {
        int separator = value.indexOf('.');
        if (separator <= 0 || separator == value.length() - 1) {
            return -1L;
        }

        String timestamp = value.substring(0, separator);
        String signature = value.substring(separator + 1);
        if (!MessageDigest.isEqual(
                signature.getBytes(StandardCharsets.UTF_8),
                sign(timestamp).getBytes(StandardCharsets.UTF_8)
        )) {
            return -1L;
        }

        try {
            return Long.parseLong(timestamp);
        } catch (NumberFormatException exception) {
            return -1L;
        }
    }

    private String sign(String timestamp) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(signingKey, HMAC_ALGORITHM));
            byte[] signature = mac.doFinal(
                    (COOKIE_PAYLOAD_PREFIX + timestamp).getBytes(StandardCharsets.UTF_8)
            );
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not sign remember-me start cookie", exception);
        }
    }

    private static Cookie findCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie;
            }
        }
        return null;
    }
}
