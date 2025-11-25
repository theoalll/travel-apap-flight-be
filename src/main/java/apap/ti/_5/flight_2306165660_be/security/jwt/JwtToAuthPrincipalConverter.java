package apap.ti._5.flight_2306165660_be.security.jwt;

import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class JwtToAuthPrincipalConverter {

    public AuthPrincipal convert(Jwt jwt) {
        return AuthPrincipal.builder()
                .userId(UUID.fromString(jwt.getSubject()))
                .username(jwt.getClaimAsString("username"))
                .email(jwt.getClaimAsString("email"))
                .role(jwt.getClaimAsString("role"))
                .build();
    }

    public AuthPrincipal getAuthenticatedPrincipal() {
        if (SecurityContextHolder.getContext().getAuthentication() != null &&
            SecurityContextHolder.getContext().getAuthentication().getPrincipal() instanceof AuthPrincipal) {
            
            return (AuthPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        }
        return null;
    }
}
