package apap.ti._5.flight_2306165660_be.service.bill;

import apap.ti._5.flight_2306165660_be.dto.bill.external.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.CouponDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.CustomerCouponDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.CustomerResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.PolicyResponseDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExternalApiService_BillTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ExternalApiService_Bill externalApiService;

    private MockHttpServletRequest mockRequest;

    @BeforeEach
    void setUp() {
        // Setup values for @Value fields using ReflectionTestUtils
        ReflectionTestUtils.setField(externalApiService, "flightBeUrl", "http://flight-service");
        ReflectionTestUtils.setField(externalApiService, "accommodationBeUrl", "http://accommodation-service");
        ReflectionTestUtils.setField(externalApiService, "insuranceBeUrl", "http://insurance-service");
        ReflectionTestUtils.setField(externalApiService, "vehicleBeUrl", "http://vehicle-service");
        ReflectionTestUtils.setField(externalApiService, "tourBeUrl", "http://tour-service");
        ReflectionTestUtils.setField(externalApiService, "couponApiKey", "dummy-api-key");

        // Mock Request Context for Authorization Header logic
        mockRequest = new MockHttpServletRequest();
        mockRequest.addHeader("Authorization", "Bearer mock-token");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mockRequest));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    // ==========================================
    // TEST METHOD: getPromoFromCoupons
    // ==========================================

    @Test
    void testGetPromoFromCoupons_Success() {
        // Arrange
        String couponCode = "DISCOUNT50";
        CouponDTO mockCoupon = CouponDTO.builder().id("C1").name("Promo").percentOff(50).build();
        CustomerCouponDTO customerCouponDTO = new CustomerCouponDTO();
        customerCouponDTO.setCoupon(mockCoupon);

        BaseResponseDTO<CustomerCouponDTO> mockResponse = new BaseResponseDTO<>();
        mockResponse.setData(customerCouponDTO);

        when(restTemplate.exchange(
                eq("http://vehicle-service/api/loyalty/coupons/use"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        // Act
        CouponDTO result = externalApiService.getPromoFromCoupons(couponCode);

        // Assert
        assertNotNull(result);
        assertEquals("Promo", result.getName());
        assertEquals(50, result.getPercentOff());
    }

    @Test
    void testGetPromoFromCoupons_NullBody() {
        // Arrange
        when(restTemplate.exchange(
                anyString(), eq(HttpMethod.POST), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(null, HttpStatus.OK));

        // Act
        CouponDTO result = externalApiService.getPromoFromCoupons("CODE");

        // Assert
        assertNotNull(result);
        assertTrue(result.getMessage().contains("Coupon response body is null"));
    }

    @Test
    void testGetPromoFromCoupons_Exception() {
        // Arrange
        when(restTemplate.exchange(
                anyString(), eq(HttpMethod.POST), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenThrow(new RuntimeException("Connection Error"));

        // Act
        CouponDTO result = externalApiService.getPromoFromCoupons("CODE");

        // Assert
        assertNotNull(result);
        assertEquals("Connection Error", result.getMessage());
    }

    // ==========================================
    // TEST METHOD: getCustomerSaldo
    // ==========================================

    @Test
    void testGetCustomerSaldo_Success() {
        // Arrange
        UUID customerId = UUID.randomUUID();
        CustomerResponseDTO mockCustomer = new CustomerResponseDTO();
        mockCustomer.setBalance(100000L);

        BaseResponseDTO<CustomerResponseDTO> mockResponse = new BaseResponseDTO<>();
        mockResponse.setData(mockCustomer);

        when(restTemplate.exchange(
                contains("/api/profile/customers/"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        // Act
        Long balance = externalApiService.getCustomerSaldo(customerId);

        // Assert
        assertEquals(100000L, balance);
    }

    @Test
    void testGetCustomerSaldo_Exception() {
        // Arrange
        when(restTemplate.exchange(
                anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenThrow(new RuntimeException("API Error"));

        // Act
        Long balance = externalApiService.getCustomerSaldo(UUID.randomUUID());

        // Assert
        assertEquals(-1L, balance);
    }

    // ==========================================
    // TEST METHOD: deductCustomerSaldo
    // ==========================================

    @Test
    void testDeductCustomerSaldo_ExceptionHandling() {
        // NOTE: Method deductCustomerSaldo membuat "new RestTemplate()" di dalam method-nya (hard dependency).
        // Kita tidak bisa men-mock RestTemplate lokal tersebut dengan @Mock standar.
        // Namun, kita bisa memastikan blok catch tereksekusi ketika koneksi gagal (karena URL dummy).
        // Ini memastikan coverage masuk ke blok catch dan return value -1.

        // Act
        Long result = externalApiService.deductCustomerSaldo(UUID.randomUUID(), 5000L);

        // Assert
        assertEquals(-1L, result, "Should return -1 when exception occurs (e.g. invalid URL)");
    }

    // ==========================================
    // TEST METHOD: getPolicy
    // ==========================================

    @Test
    void testGetPolicy_Success() {
        // Arrange
        String policyId = "POL-123";
        PolicyResponseDTO mockPolicy = PolicyResponseDTO.builder().id(policyId).status("ACTIVE").build();
        BaseResponseDTO<PolicyResponseDTO> mockResponse = new BaseResponseDTO<>();
        mockResponse.setData(mockPolicy);

        when(restTemplate.exchange(
                contains("/api/policies/"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        // Act
        PolicyResponseDTO result = externalApiService.getPolicy(policyId);

        // Assert
        assertNotNull(result);
        assertEquals("POL-123", result.getId());
    }

    @Test
    void testGetPolicy_Exception() {
        // Arrange
        when(restTemplate.exchange(
                anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)
        )).thenThrow(new RuntimeException("Service Down"));

        // Act
        PolicyResponseDTO result = externalApiService.getPolicy("POL-123");

        // Assert
        assertNotNull(result);
        assertTrue(result.getMessage().contains("Error fetching ordered plan"));
    }

    // ==========================================
    // TEST METHOD: callbackPaymentStatus (SWITCH CASE COVERAGE)
    // ==========================================

    @Test
    void testCallbackPaymentStatus_Flight() {
        // Arrange
        mockExchangeSuccess();

        // Act
        String result = externalApiService.callbackPaymentStatus("Flight", "REF-001");

        // Assert
        assertEquals("success", result);
        verify(restTemplate).exchange(eq("http://flight-service/api/bookings/REF-001/payment-callback"), eq(HttpMethod.POST), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    void testCallbackPaymentStatus_Accommodation() {
        // Arrange
        mockExchangeSuccess();

        // Act
        String result = externalApiService.callbackPaymentStatus("Accommodation", "REF-002");

        // Assert
        assertEquals("success", result);
        verify(restTemplate).exchange(eq("http://accommodation-service/api/accommodations/bookings/REF-002/payment-callback"), eq(HttpMethod.POST), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    void testCallbackPaymentStatus_Insurance() {
        // Arrange
        mockExchangeSuccess();

        // Act
        String result = externalApiService.callbackPaymentStatus("Insurance", "REF-003");

        // Assert
        assertEquals("success", result);
        verify(restTemplate).exchange(eq("http://insurance-service/api/policies/REF-003/payment-callback"), eq(HttpMethod.POST), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    void testCallbackPaymentStatus_VehicleRental() {
        // Arrange
        mockExchangeSuccess();

        // Act
        String result = externalApiService.callbackPaymentStatus("VehicleRental", "REF-004");

        // Assert
        assertEquals("success", result);
        verify(restTemplate).exchange(eq("http://vehicle-service/api/vehicles/rentals/REF-004/payment-callback"), eq(HttpMethod.POST), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    void testCallbackPaymentStatus_TourPackage() {
        // Arrange
        mockExchangeSuccess();

        // Act
        String result = externalApiService.callbackPaymentStatus("TourPackage", "REF-005");

        // Assert
        assertEquals("success", result);
        verify(restTemplate).exchange(eq("http://tour-service/api/tours/bookings/REF-005/payment-callback"), eq(HttpMethod.POST), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    void testCallbackPaymentStatus_UnknownService() {
        // Act (Default Switch Case -> URL empty -> RestTemplate throws Exception or 404)
        // Since URL is empty string "", restTemplate likely throws IllegalArgumentException or similar immediately
        String result = externalApiService.callbackPaymentStatus("UnknownService", "REF-006");

        // Assert
        assertTrue(result.contains("Error sending payment status callback"));
    }

    @Test
    void testCallbackPaymentStatus_ApiError() {
        // Arrange
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR));

        // Act
        String result = externalApiService.callbackPaymentStatus("Flight", "REF-ERR");

        // Assert
        assertTrue(result.contains("Failed to send payment status callback"));
    }

    // Helper method to mock successful exchange
    private void mockExchangeSuccess() {
        BaseResponseDTO<Object> response = new BaseResponseDTO<>();
        response.setStatus(200);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(new ResponseEntity<>(response, HttpStatus.OK));
    }
}