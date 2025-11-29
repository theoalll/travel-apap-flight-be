package apap.ti._5.flight_2306165660_be.security.jwt;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;

import java.security.PublicKey;

@Component
@RequiredArgsConstructor
public class RemoteJwtKeyProvider {

    private final RestTemplate restTemplate;

    @Value("${auth-service.public-key-url}")
    private String publicKeyUrl;

    private PublicKey cachedKey;

    /**
     * Lazy load public key from auth microservice.
     * If public key is not cached, fetch it from auth microservice and cache it.
     * If public key is blank or null, throw IllegalStateException.
     *
     * @return public key
     */
    @SuppressWarnings("null")
    public PublicKey getPublicKey() {
        // lazy load public key from auth microservice
        if (cachedKey == null) {
            String pem = restTemplate.getForObject(publicKeyUrl, String.class);

            if (pem == null || pem.isBlank()) {
                throw new IllegalStateException("Failed to fetch public key from auth microservice");
            }
            this.cachedKey = PemUtils.parsePublicKey(pem);
        }
        return this.cachedKey;
    }
}