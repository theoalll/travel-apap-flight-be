package apap.ti._5.flight_2306165660_be.security.jwt;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;

import java.security.interfaces.RSAPublicKey;

@Service
@RequiredArgsConstructor
public class JwtClaimService {

    private final RemoteJwtKeyProvider jwtKeyProvider;
    private JwtDecoder jwtDecoder;

    @PostConstruct
    public void init() {
        this.jwtDecoder = NimbusJwtDecoder
                .withPublicKey((RSAPublicKey) jwtKeyProvider.getPublicKey())
                .build();
    }

    public Jwt decode(String token) {
        return jwtDecoder.decode(token);
    }
}
