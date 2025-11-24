package apap.ti._5.flight_2306165660_be.security.jwt;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthPrincipal {
    private String userId;
    private String username;
    private String email;
    private String role;
}
