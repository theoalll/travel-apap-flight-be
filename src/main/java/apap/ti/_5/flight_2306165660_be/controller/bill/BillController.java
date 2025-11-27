package apap.ti._5.flight_2306165660_be.controller.bill;

import java.util.Date;
import java.util.List;
import java.util.UUID;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import apap.ti._5.flight_2306165660_be.dto.bill.request.AddBillDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.response.BillResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.security.jwt.JwtToAuthPrincipalConverter;
import apap.ti._5.flight_2306165660_be.service.bill.BillService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/bill")
@AllArgsConstructor
public class BillController {
    private BillService billService;
    private JwtToAuthPrincipalConverter jwtToAuthPrincipalConverter;

    @GetMapping("")
    public ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> getAllBills(
        @RequestParam(required = false) UUID customerId,
        @RequestParam(required = false) String serviceName,
        @RequestParam(required = false) Integer status
    ) {
        var baseResponseDTO = new BaseResponseDTO<List<BillResponseDTO>>();

        List<BillResponseDTO> bills = billService.getBillByServiceName(serviceName, status, customerId);

        if (bills.isEmpty()) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setData(bills);
            baseResponseDTO.setMessage("No bills found");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(bills);
        baseResponseDTO.setMessage("Bills data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<BillResponseDTO>> createBill(
        @Valid @RequestBody AddBillDTO billRequestDTO,
        BindingResult bindingResult
    ) {
        var baseResponseDTO = new BaseResponseDTO<BillResponseDTO>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (var error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Validation errors: " + errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        BillResponseDTO createdBill = billService.createBill(billRequestDTO);

        if (createdBill.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage(createdBill.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(createdBill);
        baseResponseDTO.setMessage("Bill created successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }

    @GetMapping("/customer")
    public ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> getBillsByCustomerId(
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) String sortBy,
        @RequestParam(required = false) String sortDirection
    ) {
        UUID customerId = jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getUserId();

        if (customerId == null) {
            var errorResponse = new BaseResponseDTO<List<BillResponseDTO>>();
            errorResponse.setStatus(HttpStatus.UNAUTHORIZED.value());
            errorResponse.setMessage("Unauthorized: Customer ID not found in token");
            errorResponse.setTimestamp(new Date());
            return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
        }

        var baseResponseDTO = new BaseResponseDTO<List<BillResponseDTO>>();

        // UPDATE DI SINI: Teruskan parameter sortBy dan sortDirection ke service
        List<BillResponseDTO> bills = billService.getBillsByCustomerId(customerId, status, sortBy, sortDirection);
        
        if (bills.isEmpty()) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setData(bills);
            baseResponseDTO.setMessage("No bills found");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND); // Atau OK tergantung spec
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(bills);
        baseResponseDTO.setMessage("Bills data for customer " + customerId + " retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @GetMapping("/{serviceName}")
    public ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> getBillByServiceName(
           @PathVariable String serviceName,
           @RequestParam(required = false) Integer status,
           @RequestParam(required = false) UUID customerId
        ) {
        var baseResponseDTO = new BaseResponseDTO<List<BillResponseDTO>>();
        List<BillResponseDTO> bills = billService.getBillByServiceName(
            serviceName,
            status,
            customerId
        );
        if (bills == null || bills.isEmpty()) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setData(bills);
            baseResponseDTO.setMessage("No bills found for service: " + serviceName);
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(bills);
        baseResponseDTO.setMessage("Bills for service " + serviceName + " retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @GetMapping("/details/{billId}")
    public ResponseEntity<BaseResponseDTO<BillResponseDTO>> getDetailBill(@PathVariable UUID billId) {
        var baseResponseDTO = new BaseResponseDTO<BillResponseDTO>();
        BillResponseDTO bill = billService.getDetailBills(billId);

        if (bill.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Bill with id " + billId + " not found");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(bill);
        baseResponseDTO.setMessage("Bill detail retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @PostMapping("{billId}/pay")
    public ResponseEntity<BaseResponseDTO<BillResponseDTO>> payBill(
        @PathVariable UUID billId,
        @RequestParam(required = false) String couponCode) {
    var baseResponseDTO = new BaseResponseDTO<BillResponseDTO>();

        BillResponseDTO billResponseDTO = billService.payBill(billId, couponCode);

        if (billResponseDTO.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(billResponseDTO.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(billResponseDTO);
        baseResponseDTO.setMessage("Bill payment processed successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
}
