package apap.ti._5.flight_2306165660_be.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import apap.ti._5.flight_2306165660_be.security.jwt.AuthPrincipal;
import apap.ti._5.flight_2306165660_be.security.jwt.JwtToAuthPrincipalConverter;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JwtToAuthPrincipalConverterTest {

    @InjectMocks
    private JwtToAuthPrincipalConverter converter;

    @Test
    void testConvert() {
        // Arrange
        String userId = UUID.randomUUID().toString();
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn(userId);
        when(jwt.getClaimAsString("username")).thenReturn("johndoe");
        when(jwt.getClaimAsString("email")).thenReturn("john@example.com");
        when(jwt.getClaimAsString("role")).thenReturn("CUSTOMER");

        // Act
        AuthPrincipal principal = converter.convert(jwt);

        // Assert
        assertEquals(UUID.fromString(userId), principal.getUserId());
        assertEquals("johndoe", principal.getUsername());
        assertEquals("john@example.com", principal.getEmail());
        assertEquals("CUSTOMER", principal.getRole());
    }

    @Test
    void testGetAuthenticatedPrincipal_Success() {
        // Arrange
        AuthPrincipal mockPrincipal = AuthPrincipal.builder()
                .userId(UUID.randomUUID())
                .username("testUser")
                .build();
        
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(mockPrincipal);
        
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        
        SecurityContextHolder.setContext(securityContext);

        // Act
        AuthPrincipal result = converter.getAuthenticatedPrincipal();

        // Assert
        assertNotNull(result);
        assertEquals("testUser", result.getUsername());
        
        // Cleanup
        SecurityContextHolder.clearContext();
    }
    
    @Test
    void testGetAuthenticatedPrincipal_NullContext() {
        // Arrange
        SecurityContextHolder.clearContext();

        // Act
        AuthPrincipal result = converter.getAuthenticatedPrincipal();

        // Assert
        assertNull(result);
    }
}