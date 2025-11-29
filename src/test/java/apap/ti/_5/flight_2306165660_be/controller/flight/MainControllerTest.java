package apap.ti._5.flight_2306165660_be.controller.flight;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.HomeDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.security.jwt.AuthPrincipal;
import apap.ti._5.flight_2306165660_be.security.jwt.JwtToAuthPrincipalConverter;
import apap.ti._5.flight_2306165660_be.service.flight.AirlineService;
import apap.ti._5.flight_2306165660_be.service.flight.BookingService;
import apap.ti._5.flight_2306165660_be.service.flight.FlightService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MainControllerTest {

    @Mock
    private FlightService flightService;

    @Mock
    private BookingService bookingService;

    @Mock
    private AirlineService airlineService;

    @Mock
    private JwtToAuthPrincipalConverter jwtToAuthPrincipalConverter;

    @InjectMocks
    private MainController mainController;

    private AuthPrincipal mockAuthPrincipal;

    @BeforeEach
    void setUp() {
        mockAuthPrincipal = AuthPrincipal.builder()
                .userId(UUID.randomUUID())
                .username("testUser")
                .email("test@example.com")
                .role("CUSTOMER")
                .build();
    }

    @Test
    void testHelloWorld_Success() {
        // Arrange
        List<AirlineResponseDTO> mockAirlines = new ArrayList<>();
        mockAirlines.add(new AirlineResponseDTO());
        mockAirlines.add(new AirlineResponseDTO());

        when(airlineService.getAllAirlines()).thenReturn(mockAirlines);
        when(flightService.getActiveFlightTodayQty()).thenReturn(5);
        when(bookingService.getBookingCreatedTodayQty()).thenReturn(10);

        // Act
        ResponseEntity<BaseResponseDTO<HomeDTO>> response = mainController.getDashboard();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Dashboard data retrieved successfully", response.getBody().getMessage());
        
        HomeDTO data = response.getBody().getData();
        assertNotNull(data);
        assertEquals(2, data.getAirlineRegistered());
        assertEquals(5, data.getActiveFlightToday());
        assertEquals(10, data.getBookingMadeToday());

        verify(airlineService, times(1)).getAllAirlines();
        verify(flightService, times(1)).getActiveFlightTodayQty();
        verify(bookingService, times(1)).getBookingCreatedTodayQty();
    }

    @Test
    void testGetUser_Success() {
        // Arrange
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(mockAuthPrincipal);

        // Act
        ResponseEntity<String> response = mainController.getUser();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        String body = response.getBody();
        assertNotNull(body);
        assertTrue(body.contains("User ID: " + mockAuthPrincipal.getUserId()));
        assertTrue(body.contains("Username: testUser"));
        assertTrue(body.contains("Email: test@example.com"));
        assertTrue(body.contains("Role: CUSTOMER"));

        verify(jwtToAuthPrincipalConverter, times(4)).getAuthenticatedPrincipal();
    }

    @Test
    void testGetCustomerById_Success() {
        // Mocking SecurityContextHolder static method
        try (MockedStatic<SecurityContextHolder> mockedSecurityContextHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedSecurityContextHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getPrincipal()).thenReturn(mockAuthPrincipal);

            // Act
            ResponseEntity<BaseResponseDTO<AuthPrincipal>> response = mainController.getCustomerById();

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals("user retrieved successfully", response.getBody().getMessage());
            assertEquals(mockAuthPrincipal, response.getBody().getData());
        }
    }

    @Test
    void testGetCustomerById_NoAuthentication_ReturnsNull() {
        // Mocking SecurityContextHolder static method returning null auth
        try (MockedStatic<SecurityContextHolder> mockedSecurityContextHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);

            mockedSecurityContextHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(null);

            // Act
            ResponseEntity<BaseResponseDTO<AuthPrincipal>> response = mainController.getCustomerById();

            // Assert
            assertNull(response);
        }
    }

    @Test
    void testGetCustomerById_PrincipalNotAuthPrincipal_ReturnsNull() {
        // Mocking SecurityContextHolder where principal is just a String (not AuthPrincipal class)
        try (MockedStatic<SecurityContextHolder> mockedSecurityContextHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            mockedSecurityContextHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(authentication.getPrincipal()).thenReturn("anonymousUser"); // Bukan instance of AuthPrincipal

            // Act
            ResponseEntity<BaseResponseDTO<AuthPrincipal>> response = mainController.getCustomerById();

            // Assert
            assertNull(response);
        }
    }
}