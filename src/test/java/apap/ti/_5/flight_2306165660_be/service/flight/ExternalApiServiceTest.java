package apap.ti._5.flight_2306165660_be.service.flight;

import apap.ti._5.flight_2306165660_be.dto.flight.external.request.AddBillDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.external.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.external.response.BillResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.external.response.CustomerResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExternalApiServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private HttpServletRequest httpServletRequest;

    @InjectMocks
    private ExternalApiService externalApiService;

    private final String billBeUrl = "http://bill-service";
    private final String tourBeUrl = "http://tour-service";
    private final String apiKey = "dummy-api-key";

    @BeforeEach
    void setUp() {
        // Menyuntikkan nilai @Value menggunakan ReflectionTestUtils
        ReflectionTestUtils.setField(externalApiService, "billBeUrl", billBeUrl);
        ReflectionTestUtils.setField(externalApiService, "tourBeUrl", tourBeUrl);
        ReflectionTestUtils.setField(externalApiService, "apiKey", apiKey);

        // Mock RequestContextHolder untuk Authorization header
        ServletRequestAttributes servletRequestAttributes = new ServletRequestAttributes(httpServletRequest);
        RequestContextHolder.setRequestAttributes(servletRequestAttributes);
    }

    @AfterEach
    void tearDown() {
        // Membersihkan context setelah setiap test
        RequestContextHolder.resetRequestAttributes();
    }

    // ========================== CREATE BILL TESTS ==========================

    @Test
    void testCreateBill_Success() {
        // Setup DTOs
        AddBillDTO addBillDTO = new AddBillDTO();
        addBillDTO.setAmount(10000L);
        
        BillResponseDTO billResponseDTO = BillResponseDTO.builder()
                .id(UUID.randomUUID())
                .amount(10000L)
                .build();
        
        BaseResponseDTO<BillResponseDTO> baseResponse = new BaseResponseDTO<>();
        baseResponse.setData(billResponseDTO);
        baseResponse.setStatus(HttpStatus.OK.value());

        // Mock Header Authorization
        when(httpServletRequest.getHeader("Authorization")).thenReturn("Bearer valid-token");

        // Mock RestTemplate response
        ResponseEntity<BaseResponseDTO<BillResponseDTO>> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);
        when(restTemplate.exchange(
                eq(billBeUrl + "/api/bill/create"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Execute
        BillResponseDTO result = externalApiService.createBill(addBillDTO);

        // Assert
        assertNotNull(result);
        assertEquals(billResponseDTO.getId(), result.getId());

        // Verify Headers (Authorization & API-KEY)
        ArgumentCaptor<HttpEntity<AddBillDTO>> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
        verify(restTemplate).exchange(anyString(), any(HttpMethod.class), entityCaptor.capture(), any(ParameterizedTypeReference.class));
        
        HttpHeaders headers = entityCaptor.getValue().getHeaders();
        assertEquals("Bearer valid-token", headers.getFirst("Authorization"));
        assertEquals(apiKey, headers.getFirst("API-KEY"));
        assertEquals(MediaType.APPLICATION_JSON, headers.getContentType());
    }

@Test
    void testCreateBill_NoAuthHeader_ShouldStillAddApiKey() {
        AddBillDTO addBillDTO = new AddBillDTO();
        BaseResponseDTO<BillResponseDTO> baseResponse = new BaseResponseDTO<>();
        baseResponse.setData(new BillResponseDTO());

        // Mock No Header Authorization
        when(httpServletRequest.getHeader("Authorization")).thenReturn(null);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            anyString(), 
            any(HttpMethod.class), 
            any(HttpEntity.class), 
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        externalApiService.createBill(addBillDTO);

        // Verify Headers
        ArgumentCaptor<HttpEntity<AddBillDTO>> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
        
        verify(restTemplate).exchange(
            anyString(), 
            any(HttpMethod.class), 
            entityCaptor.capture(), 
            any(ParameterizedTypeReference.class)
        );

        HttpHeaders headers = entityCaptor.getValue().getHeaders();
        assertNull(headers.getFirst("Authorization"));
        assertEquals(apiKey, headers.getFirst("API-KEY"));
    }

    @Test
    void testCreateBill_Exception_ShouldReturnErrorDTO() {
        AddBillDTO addBillDTO = new AddBillDTO();
        
        // Mock Exception
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Connection Timeout"));

        // Execute
        BillResponseDTO result = externalApiService.createBill(addBillDTO);

        // Assert
        assertNotNull(result);
        assertNull(result.getId());
        assertEquals("Connection Timeout", result.getMessage());
    }

    // ========================== GET CUSTOMER BY EMAIL TESTS ==========================

    @Test
    void testGetCustomerByEmail_Success() {
        String email = "test@example.com";
        CustomerResponseDTO customerDTO = new CustomerResponseDTO();
        customerDTO.setEmail(email);
        customerDTO.setName("Test User");

        BaseResponseDTO<List<CustomerResponseDTO>> baseResponse = new BaseResponseDTO<>();
        baseResponse.setData(Collections.singletonList(customerDTO));

        // Mock RestTemplate
        ResponseEntity<BaseResponseDTO<List<CustomerResponseDTO>>> responseEntity = new ResponseEntity<>(baseResponse, HttpStatus.OK);
        when(restTemplate.exchange(
                eq(tourBeUrl + "/api/profile/customers?email=" + email),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Execute
        CustomerResponseDTO result = externalApiService.getCustomerByEmail(email);

        // Assert
        assertNotNull(result);
        assertEquals(email, result.getEmail());
        assertEquals("Test User", result.getName());
    }

    @Test
    void testGetCustomerByEmail_Exception_ShouldReturnNull() {
        String email = "error@example.com";

        // Mock Exception
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("Service Unavailable"));

        // Execute
        CustomerResponseDTO result = externalApiService.getCustomerByEmail(email);

        // Assert
        assertNull(result);
    }
}