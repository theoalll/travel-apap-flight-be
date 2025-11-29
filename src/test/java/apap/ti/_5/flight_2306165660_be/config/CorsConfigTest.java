package apap.ti._5.flight_2306165660_be.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CorsConfigTest {

    @InjectMocks
    private CorsConfig corsConfig;

    @Test
    void testCorsConfigurer() {
        // Arrange
        ReflectionTestUtils.setField(corsConfig, "allowedOrigins", "http://localhost:3000,http://example.com");

        // Mocking CorsRegistry dan CorsRegistration
        CorsRegistry registry = mock(CorsRegistry.class);
        CorsRegistration registration = mock(CorsRegistration.class);

        // Chain mocking
        when(registry.addMapping(anyString())).thenReturn(registration);
        
        // Stubbing untuk method varargs (gunakan any(String[].class))
        when(registration.allowedOrigins(any(String[].class))).thenReturn(registration);
        when(registration.allowedMethods(any(String[].class))).thenReturn(registration);
        when(registration.allowedHeaders(any(String[].class))).thenReturn(registration);
        when(registration.exposedHeaders(any(String[].class))).thenReturn(registration);
        when(registration.allowCredentials(anyBoolean())).thenReturn(registration);

        // Act
        WebMvcConfigurer configurer = corsConfig.corsConfigurer();
        assertNotNull(configurer);
        
        configurer.addCorsMappings(registry);

        // Assert
        verify(registry).addMapping("/**");
        
        // Mockito otomatis menangani varargs ini.
        verify(registration).allowedOrigins("http://localhost:3000", "http://example.com");
        
        verify(registration).allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
        verify(registration).allowedHeaders("*");
        verify(registration).allowCredentials(true);
        verify(registration).exposedHeaders("Authorization");
    }
}