package apap.ti._5.flight_2306165660_be.security.jwt;

import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class JwtToAuthPrincipalConverter {

    /**
     * Converts a JWT into an AuthPrincipal object.
     *
     * @param jwt the JWT to convert
     * @return an AuthPrincipal object with the user id, username, email and role from the JWT
     * @throws NullPointerException if the jwt is null or if the jwt does not contain the required claims
     */
    public AuthPrincipal convert(Jwt jwt) {
        return AuthPrincipal.builder()
                .userId(UUID.fromString(jwt.getSubject()))
                .username(jwt.getClaimAsString("username"))
                .email(jwt.getClaimAsString("email"))
                .role(jwt.getClaimAsString("role"))
                .build();
    }

    /**
     * Get the authenticated principal from the security context.
     * If the principal is not an instance of AuthPrincipal, return null.
     * @return The authenticated principal, or null if the principal is not an instance of AuthPrincipal.
     */
    public AuthPrincipal getAuthenticatedPrincipal() {
        if (SecurityContextHolder.getContext().getAuthentication() != null &&
            SecurityContextHolder.getContext().getAuthentication().getPrincipal() instanceof AuthPrincipal) {
            
            return (AuthPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        }
        return null;
    }
}
