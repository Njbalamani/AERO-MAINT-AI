package com.aeromaint.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public final class SecurityUtils {
    private SecurityUtils() {}

    public static Optional<UserPrincipal> principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal p) {
            return Optional.of(p);
        }
        return Optional.empty();
    }

    public static UserPrincipal requirePrincipal() {
        return principal().orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("Authentication required"));
    }

    public static Long orgId() {
        return requirePrincipal().getOrganizationId();
    }

    public static Long userId() {
        return requirePrincipal().getId();
    }

    public static String username() {
        return principal().map(UserPrincipal::getUsername).orElse("system");
    }
}
