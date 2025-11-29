package apap.ti._5.flight_2306165660_be.controller.bill;

import apap.ti._5.flight_2306165660_be.dto.bill.request.AddBillDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.request.UpdateBillDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.response.BillResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.bill.BillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BillControllerTest {

    @Mock
    private BillService billService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private BillController billController;

    private BillResponseDTO billResponseDTO;
    private AddBillDTO addBillDTO;
    private UpdateBillDTO updateBillDTO;
    private UUID billId;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        billId = UUID.randomUUID();
        customerId = UUID.randomUUID();

        billResponseDTO = BillResponseDTO.builder()
                .id(billId)
                .customerId(customerId)
                .serviceName("Flight")
                .amount(100000L)
                .message("Success")
                .build();

        addBillDTO = AddBillDTO.builder()
                .customerId(customerId)
                .serviceName("Flight")
                .amount(100000L)
                .build();

        updateBillDTO = UpdateBillDTO.builder()
                .customerId(customerId)
                .serviceName("Flight")
                .amount(200000L)
                .build();
    }

    // ================= GET ALL BILLS =================

    @Test
    void testGetAllBills_Success() {
        List<BillResponseDTO> bills = new ArrayList<>();
        bills.add(billResponseDTO);

        when(billService.getBill(any(), any(), any(), any(), any())).thenReturn(bills);

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> response = billController.getAllBills(customerId, "Flight", 0, "date", "asc");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Bills data retrieved successfully", response.getBody().getMessage());
        verify(billService, times(1)).getBill(any(), any(), any(), any(), any());
    }

    @Test
    void testGetAllBills_NotFound_NullList() {
        when(billService.getBill(any(), any(), any(), any(), any())).thenReturn(null);

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> response = billController.getAllBills(null, null, null, null, null);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("No bills found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testGetAllBills_NotFound_EmptyList() {
        when(billService.getBill(any(), any(), any(), any(), any())).thenReturn(Collections.emptyList());

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> response = billController.getAllBills(null, null, null, null, null);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("No bills found", response.getBody().getMessage());
        assertTrue(response.getBody().getData().isEmpty());
    }

    // ================= GET SERVICE BILLS =================

    @Test
    void testGetServiceBills_Success() {
        List<BillResponseDTO> bills = new ArrayList<>();
        bills.add(billResponseDTO);

        when(billService.getBill(eq("Flight"), any(), any(), eq(null), eq(null))).thenReturn(bills);

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> response = billController.getServiceBills("Flight", customerId, 0);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(bills, response.getBody().getData());
        assertEquals("Bills data retrieved successfully", response.getBody().getMessage());
    }

    @Test
    void testGetServiceBills_NotFound() {
        when(billService.getBill(eq("Flight"), any(), any(), eq(null), eq(null))).thenReturn(Collections.emptyList());

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> response = billController.getServiceBills("Flight", customerId, 0);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("No bills found", response.getBody().getMessage());
    }

    // ================= GET CUSTOMER BILLS =================

    @Test
    void testGetCustomerBills_Success() {
        List<BillResponseDTO> bills = new ArrayList<>();
        bills.add(billResponseDTO);

        when(billService.getBill(eq(null), any(), eq(null), any(), any())).thenReturn(bills);

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> response = billController.getCustomerBills(0, "date", "desc");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(bills, response.getBody().getData());
        assertEquals("Bills data retrieved successfully", response.getBody().getMessage());
    }

    @Test
    void testGetCustomerBills_NotFound() {
        when(billService.getBill(eq(null), any(), eq(null), any(), any())).thenReturn(new ArrayList<>());

        ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> response = billController.getCustomerBills(0, "date", "desc");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("No bills found", response.getBody().getMessage());
    }

    // ================= CREATE BILL =================

    @Test
    void testCreateBill_Success() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(billService.createBill(any(AddBillDTO.class))).thenReturn(billResponseDTO);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = billController.createBill(addBillDTO, bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(billResponseDTO, response.getBody().getData());
        assertEquals("Bill created successfully", response.getBody().getMessage());
    }

    @Test
    void testCreateBill_ValidationError() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError fieldError = new FieldError("addBillDTO", "amount", "Amount is required");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = billController.createBill(addBillDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Validation errors"));
        assertTrue(response.getBody().getMessage().contains("Amount is required"));
        verify(billService, never()).createBill(any());
    }

    @Test
    void testCreateBill_InternalServerError_IdNull() {
        BillResponseDTO failedResponse = BillResponseDTO.builder().id(null).message("Failed").build();

        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(billService.createBill(any(AddBillDTO.class))).thenReturn(failedResponse);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = billController.createBill(addBillDTO, bindingResult);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Failed", response.getBody().getMessage());
    }

    // ================= GET DETAIL BILL =================

    @Test
    void testGetDetailBill_Success() {
        when(billService.getDetailBills(billId)).thenReturn(billResponseDTO);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = billController.getDetailBill(billId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(billResponseDTO, response.getBody().getData());
        assertEquals("Bill detail retrieved successfully", response.getBody().getMessage());
    }

    @Test
    void testGetDetailBill_NotFound_IdNull() {
        BillResponseDTO notFoundResponse = BillResponseDTO.builder().id(null).build();
        when(billService.getDetailBills(billId)).thenReturn(notFoundResponse);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = billController.getDetailBill(billId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Bill with id " + billId + " not found", response.getBody().getMessage());
    }

    // ================= PAY BILL =================

    @Test
    void testPayBill_Success() {
        when(billService.payBill(eq(billId), any())).thenReturn(billResponseDTO);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = billController.payBill(billId, "COUPON123");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(billResponseDTO, response.getBody().getData());
        assertEquals("Bill payment processed successfully", response.getBody().getMessage());
    }

    @Test
    void testPayBill_BadRequest_IdNull() {
        BillResponseDTO failedResponse = BillResponseDTO.builder().id(null).message("Payment Failed").build();
        when(billService.payBill(eq(billId), any())).thenReturn(failedResponse);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = billController.payBill(billId, null);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Payment Failed", response.getBody().getMessage());
    }

    // ================= UPDATE BILL =================

    @Test
    void testUpdateBill_Success() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(billService.updateBill(eq(billId), any(UpdateBillDTO.class))).thenReturn(billResponseDTO);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = billController.updateBill(billId, updateBillDTO, bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(billResponseDTO, response.getBody().getData());
        assertEquals("Bill updated successfully", response.getBody().getMessage());
    }

    @Test
    void testUpdateBill_ValidationError() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError fieldError = new FieldError("updateBillDTO", "serviceName", "Service Name required");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = billController.updateBill(billId, updateBillDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Validation errors"));
        verify(billService, never()).updateBill(any(), any());
    }

    @Test
    void testUpdateBill_NotFound_ServiceReturnsNull() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(billService.updateBill(eq(billId), any(UpdateBillDTO.class))).thenReturn(null);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = billController.updateBill(billId, updateBillDTO, bindingResult);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Bill with id " + billId + " not found", response.getBody().getMessage());
    }

    @Test
    void testUpdateBill_InternalServerError_IdNull() {
        BillResponseDTO failedResponse = BillResponseDTO.builder().id(null).message("Update Failed").build();

        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(billService.updateBill(eq(billId), any(UpdateBillDTO.class))).thenReturn(failedResponse);

        ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = billController.updateBill(billId, updateBillDTO, bindingResult);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Update Failed", response.getBody().getMessage());
    }
}