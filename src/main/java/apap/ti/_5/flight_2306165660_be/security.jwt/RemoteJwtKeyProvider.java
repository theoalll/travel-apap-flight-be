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

    // TODO: nanti kalian annotate field ini dengan @Value("${auth-service.public-key-url}") di application.yaml
    // jangan dihardcode link gitlabnya. di application.yaml juga linknya sebaiknya jangan langsung ditaro yaa, pakai .env aja
    // private String publicKeyUrl =
    //         "https://gitlab.cs.ui.ac.id/apap-2025/tugas-individu/ti-2306217071/-/raw/dev/keys/public.pem?ref_type=heads";

    @Value("${auth-service.public-key-url}")
    private String publicKeyUrl;

    private PublicKey cachedKey;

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