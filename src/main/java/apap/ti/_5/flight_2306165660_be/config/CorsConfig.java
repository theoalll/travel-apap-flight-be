package apap.ti._5.flight_2306165660_be.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Value("${CORS_ALLOWED_ORIGINS}")
    private String allowedOrigins;

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
        /**
         * Method to add CORS mapping.
         * This method will add CORS mapping for all endpoint with allowed origins, 
         * allowed methods, allowed headers and exposed headers.
         * 
         * @param registry CORS registry
         */
            @SuppressWarnings("null")
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                String[] origins    = allowedOrigins.split(",");
                registry
                        .addMapping("/**")
                        .allowedOrigins(
                                origins
                        )
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true)
                        .exposedHeaders("Authorization");
            }
        };
    }
}