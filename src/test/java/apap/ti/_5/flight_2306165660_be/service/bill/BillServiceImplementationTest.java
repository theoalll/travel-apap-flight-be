package apap.ti._5.flight_2306165660_be.service.bill;

import apap.ti._5.flight_2306165660_be.dto.bill.external.response.CouponDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.PolicyResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.request.AddBillDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.request.UpdateBillDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.response.BillResponseDTO;
import apap.ti._5.flight_2306165660_be.model.bill.Bill;
import apap.ti._5.flight_2306165660_be.repository.bill.BillRepository;
import apap.ti._5.flight_2306165660_be.security.jwt.AuthPrincipal;
import apap.ti._5.flight_2306165660_be.security.jwt.JwtToAuthPrincipalConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BillServiceImplementationTest {

    @Mock
    private BillRepository billRepository;

    @Mock
    private ExternalApiService_Bill externalApiService;

    @Mock
    private JwtToAuthPrincipalConverter jwtToAuthPrincipalConverter;

    @InjectMocks
    private BillServiceImplementation billService;

    private Bill bill;
    private UUID billId;
    private UUID customerId;
    private AddBillDTO addBillDTO;
    private UpdateBillDTO updateBillDTO;

    @BeforeEach
    void setUp() {
        billId = UUID.randomUUID();
        customerId = UUID.randomUUID();

        bill = Bill.builder()
                .id(billId)
                .customerId(customerId)
                .serviceName("Flight")
                .serviceReferenceId("REF001")
                .description("Flight Booking")
                .amount(1000000L)
                .status(0) // Unpaid
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .build();

        addBillDTO = AddBillDTO.builder()
                .customerId(customerId)
                .serviceName("Flight")
                .serviceReferenceId("REF001")
                .description("Flight Booking")
                .amount(1000000L)
                .build();

        updateBillDTO = UpdateBillDTO.builder()
                .customerId(customerId)
                .serviceName("Flight")
                .serviceReferenceId("REF002")
                .amount(2000000L)
                .build();
    }

    // ================= CREATE BILL =================

    @Test
    void testCreateBill_Success() {
        when(billRepository.save(any(Bill.class))).thenReturn(bill);

        BillResponseDTO response = billService.createBill(addBillDTO);

        assertNotNull(response);
        assertEquals("Flight", response.getServiceName());
        assertEquals("Bill created successfully", response.getMessage());
        verify(billRepository, times(1)).save(any(Bill.class));
    }

    @Test
    void testCreateBill_InvalidServiceName() {
        addBillDTO.setServiceName("InvalidService");

        BillResponseDTO response = billService.createBill(addBillDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Invalid service name"));
        verify(billRepository, never()).save(any(Bill.class));
    }

    // ================= UPDATE BILL =================

    @Test
    void testUpdateBill_Success() {
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill));
        
        Bill updatedBill = bill.toBuilder()
                .amount(updateBillDTO.getAmount())
                .build();
        when(billRepository.save(any(Bill.class))).thenReturn(updatedBill);

        BillResponseDTO response = billService.updateBill(billId, updateBillDTO);

        assertNotNull(response);
        assertEquals(2000000L, response.getAmount());
        assertEquals("Bill updated successfully", response.getMessage());
    }

    @Test
    void testUpdateBill_NotFound() {
        when(billRepository.findById(billId)).thenReturn(Optional.empty());

        BillResponseDTO response = billService.updateBill(billId, updateBillDTO);

        assertNull(response);
    }

    @Test
    void testUpdateBill_AlreadyPaid() {
        bill.setStatus(1); // Paid
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill));

        BillResponseDTO response = billService.updateBill(billId, updateBillDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Cannot update paid bill"));
        verify(billRepository, never()).save(any(Bill.class));
    }

    @Test
    void testUpdateBill_InvalidServiceName() {
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill));
        updateBillDTO.setServiceName("Invalid");

        BillResponseDTO response = billService.updateBill(billId, updateBillDTO);

        assertTrue(response.getMessage().contains("Invalid service name"));
        verify(billRepository, never()).save(any(Bill.class));
    }

    // ================= GET ALL & UNPAID =================

    @Test
    void testGetAllUnpaidBills() {
        when(billRepository.findByStatus(0)).thenReturn(List.of(bill));

        List<BillResponseDTO> result = billService.getAllUnpaidBills();

        assertEquals(1, result.size());
        assertEquals(0, result.get(0).getStatus());
    }

    @Test
    void testGetAllBills() {
        when(billRepository.findAll()).thenReturn(List.of(bill));

        List<BillResponseDTO> result = billService.getAllBills();

        assertEquals(1, result.size());
    }

    // ================= GET BILL (FILTER & ROLE) =================

    @Test
    void testGetBill_SuperAdmin() {
        when(billRepository.findAllByFilter(customerId, "Flight", 0)).thenReturn(List.of(bill));
        
        AuthPrincipal principal = AuthPrincipal.builder().role("SUPERADMIN").build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);

        List<BillResponseDTO> result = billService.getBill("Flight", 0, customerId, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetBill_Customer() {
        AuthPrincipal principal = AuthPrincipal.builder().userId(customerId).role("CUSTOMER").build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);
        
        when(billRepository.findByCustomerIdAndStatus(eq(customerId), eq(0), any(Sort.class)))
                .thenReturn(List.of(bill));

        List<BillResponseDTO> result = billService.getBill("Flight", 0, customerId, "createdDate", "asc");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(billRepository, times(1)).findByCustomerIdAndStatus(any(), any(), any());
    }

    @Test
    void testGetBill_FlightAirline_Success() {
        AuthPrincipal principal = AuthPrincipal.builder().role("FLIGHT_AIRLINE").build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);
        when(billRepository.findAllByFilter(customerId, "Flight", 0)).thenReturn(List.of(bill));

        List<BillResponseDTO> result = billService.getBill("Flight", 0, customerId, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetBill_FlightAirline_Mismatch() {
        AuthPrincipal principal = AuthPrincipal.builder().role("FLIGHT_AIRLINE").build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);
        // Pre-fetch list is mocked, but the check happens after fetching
        when(billRepository.findAllByFilter(customerId, "Accommodation", 0)).thenReturn(new ArrayList<>());

        List<BillResponseDTO> result = billService.getBill("Accommodation", 0, customerId, null, null);

        assertNull(result); // Because serviceName mismatch triggers return null
    }

    @Test
    void testGetBill_UnknownRole() {
        AuthPrincipal principal = AuthPrincipal.builder().role("UNKNOWN").build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);
        when(billRepository.findAllByFilter(customerId, "Flight", 0)).thenReturn(List.of(bill));

        List<BillResponseDTO> result = billService.getBill("Flight", 0, customerId, null, null);

        assertNull(result);
    }

    // ================= GET DETAIL BILLS =================

    @Test
    void testGetDetailBills_NotFound() {
        when(billRepository.findById(billId)).thenReturn(Optional.empty());

        BillResponseDTO response = billService.getDetailBills(billId);

        assertTrue(response.getMessage().contains("not found"));
    }

    @Test
    void testGetDetailBills_Customer_Success() {
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill));
        AuthPrincipal principal = AuthPrincipal.builder().userId(customerId).role("CUSTOMER").build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);

        BillResponseDTO response = billService.getDetailBills(billId);

        assertEquals(billId, response.getId());
    }

    @Test
    void testGetDetailBills_Customer_Unauthorized() {
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill));
        AuthPrincipal principal = AuthPrincipal.builder().userId(UUID.randomUUID()).role("CUSTOMER").build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);

        BillResponseDTO response = billService.getDetailBills(billId);

        assertTrue(response.getMessage().contains("Unauthorized"));
    }

    @Test
    void testGetDetailBills_Provider_Mismatch() {
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill)); // serviceName="Flight"
        AuthPrincipal principal = AuthPrincipal.builder().role("ACCOMODATION_OWNER").build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);

        BillResponseDTO response = billService.getDetailBills(billId);

        assertTrue(response.getMessage().contains("Unauthorized"));
    }

    // ================= PAY BILL =================

    @Test
    void testPayBill_Success_NoCoupon() {
        AuthPrincipal principal = AuthPrincipal.builder().userId(customerId).build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);
        when(externalApiService.getCustomerSaldo(customerId)).thenReturn(2000000L);
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill));
        when(externalApiService.deductCustomerSaldo(eq(customerId), anyLong())).thenReturn(1000000L);
        when(externalApiService.callbackPaymentStatus(anyString(), anyString())).thenReturn("success");
        when(billRepository.save(any(Bill.class))).thenAnswer(i -> i.getArguments()[0]);

        BillResponseDTO response = billService.payBill(billId, null);

        assertEquals(1, response.getStatus()); // Paid
        assertEquals("Bill paid successfully", response.getMessage());
    }

    @Test
    void testPayBill_WithCoupon_Success() {
        AuthPrincipal principal = AuthPrincipal.builder().userId(customerId).build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);
        when(externalApiService.getCustomerSaldo(customerId)).thenReturn(2000000L);
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill));

        CouponDTO coupon = CouponDTO.builder().build();
        coupon.setName("DISCOUNT10");
        coupon.setPercentOff(10);
        when(externalApiService.getPromoFromCoupons("DISCOUNT10")).thenReturn(coupon);

        when(externalApiService.deductCustomerSaldo(eq(customerId), eq(900000L))).thenReturn(1100000L);
        when(externalApiService.callbackPaymentStatus(anyString(), anyString())).thenReturn("success");
        when(billRepository.save(any(Bill.class))).thenAnswer(i -> i.getArguments()[0]);

        BillResponseDTO response = billService.payBill(billId, "DISCOUNT10");

        assertEquals(1, response.getStatus());
        assertEquals(900000L, response.getAmount()); // 1M - 10%
        assertEquals("Bill paid successfully", response.getMessage());
    }

    @Test
    void testPayBill_Unauthorized_UserNull() {
        AuthPrincipal principal = AuthPrincipal.builder().userId(null).build(); // Should not happen but covered
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);

        BillResponseDTO response = billService.payBill(billId, null);

        assertTrue(response.getMessage().contains("Unauthorized"));
    }

    @Test
    void testPayBill_Insurance_Expired() {
        bill.setServiceName("Insurance");
        bill.setServiceReferenceId("POL001");
        
        AuthPrincipal principal = AuthPrincipal.builder().userId(customerId).build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);
        when(externalApiService.getCustomerSaldo(customerId)).thenReturn(2000000L);
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill));

        PolicyResponseDTO policy = PolicyResponseDTO.builder().id("POL001").status("EXPIRED").build();
        when(externalApiService.getPolicy("POL001")).thenReturn(policy);

        BillResponseDTO response = billService.payBill(billId, null);

        assertTrue(response.getMessage().contains("already expired"));
    }

    @Test
    void testPayBill_InsufficientBalance() {
        AuthPrincipal principal = AuthPrincipal.builder().userId(customerId).build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);
        when(externalApiService.getCustomerSaldo(customerId)).thenReturn(500L); // Less than bill amount
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill));

        BillResponseDTO response = billService.payBill(billId, null);

        assertTrue(response.getMessage().contains("User balance insufficient"));
    }

    @Test
    void testPayBill_CallbackFailed() {
        AuthPrincipal principal = AuthPrincipal.builder().userId(customerId).build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);
        when(externalApiService.getCustomerSaldo(customerId)).thenReturn(2000000L);
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill));
        when(externalApiService.deductCustomerSaldo(eq(customerId), anyLong())).thenReturn(1000000L);
        
        when(externalApiService.callbackPaymentStatus(anyString(), anyString())).thenReturn("failed");

        BillResponseDTO response = billService.payBill(billId, null);

        assertTrue(response.getMessage().contains("Failed to sent callback"));
    }

    @Test
    void testPayBill_AlreadyPaid() {
        AuthPrincipal principal = AuthPrincipal.builder().userId(customerId).build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(principal);
        when(externalApiService.getCustomerSaldo(customerId)).thenReturn(2000000L);

        bill.setStatus(1); // Paid
        when(billRepository.findById(billId)).thenReturn(Optional.of(bill));

        BillResponseDTO response = billService.payBill(billId, null);

        assertTrue(response.getMessage().contains("already paid"));
    }
}