package apap.ti._5.flight_2306165660_be.config;

import apap.ti._5.flight_2306165660_be.security.ApiKeyFilter;
import apap.ti._5.flight_2306165660_be.security.jwt.JwtAuthenticationFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @Mock
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Mock
    private ApiKeyFilter apiKeyFilter;

    @InjectMocks
    private SecurityConfig securityConfig;

    @Test
    void testFilterChain() throws Exception {
        // Arrange
        HttpSecurity http = mock(HttpSecurity.class);

        // FIX: Mock concrete class 'DefaultSecurityFilterChain' agar sesuai dengan return type http.build()
        // dan hindari ClassCastException.
        DefaultSecurityFilterChain mockFilterChain = mock(DefaultSecurityFilterChain.class);

        // Mocking fluent API return values (agar chain method tidak mengembalikan null)
        when(http.cors(any())).thenReturn(http);
        when(http.csrf(any())).thenReturn(http);
        when(http.addFilterBefore(any(), any())).thenReturn(http);
        when(http.sessionManagement(any())).thenReturn(http);
        when(http.authorizeHttpRequests(any())).thenReturn(http);

        // Mengembalikan mockFilterChain yang tipe datanya sudah benar (DefaultSecurityFilterChain)
        when(http.build()).thenReturn(mockFilterChain);

        // Act
        SecurityFilterChain result = securityConfig.filterChain(http);

        // Assert
        assertNotNull(result, "SecurityFilterChain tidak boleh null");

        // Verifikasi bahwa konfigurasi dipanggil sesuai urutan logic di source code
        // 1. Verifikasi CORS dan CSRF configuration
        verify(http).cors(any()); 
        verify(http).csrf(any()); 

        // 2. Verifikasi penambahan ApiKeyFilter (sebelum UsernamePasswordAuthFilter)
        verify(http).addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class);

        // 3. Verifikasi Session Management
        verify(http).sessionManagement(any());

        // 4. Verifikasi Authorize Requests
        verify(http).authorizeHttpRequests(any());

        // 5. Verifikasi penambahan JwtAuthenticationFilter (sebelum UsernamePasswordAuthFilter)
        verify(http).addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        // 6. Verifikasi build dipanggil untuk menghasilkan chain
        verify(http).build();
    }
}