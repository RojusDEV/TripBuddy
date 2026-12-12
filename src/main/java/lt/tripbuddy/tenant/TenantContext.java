package lt.tripbuddy.tenant;

import lt.tripbuddy.auth.TokenService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class TenantContext {

    private TenantContext() {}

    public static Long current() {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken authentication) {
            return authentication.getToken().getClaim(TokenService.TENANT_CLAIM);
        }
        throw new IllegalStateException("Kliento kontekstas nenustatytas");
    }
}
