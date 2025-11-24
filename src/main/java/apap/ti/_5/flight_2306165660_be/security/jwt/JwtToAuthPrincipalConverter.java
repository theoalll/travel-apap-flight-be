package apap.ti._5.flight_2306165660_be.security.jwt;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class JwtToAuthPrincipalConverter {

    public AuthPrincipal convert(Jwt jwt) {
        return AuthPrincipal.builder()
                .userId(jwt.getSubject())
                .username(jwt.getClaimAsString("username"))
                .email(jwt.getClaimAsString("email"))
                .role(jwt.getClaimAsString("role"))
                .build();
    }
}
