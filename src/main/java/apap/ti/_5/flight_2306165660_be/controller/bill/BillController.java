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
import apap.ti._5.flight_2306165660_be.dto.bill.request.UpdateBillDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.response.BillResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.bill.BillService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PutMapping;


@RestController
@RequestMapping("/api/bill")
@AllArgsConstructor
public class BillController {
    private BillService billService;

    /**
     * Retrieve all bills based on the given parameters.
     * 
     * @param customerId the id of the customer to retrieve bills for
     * @param serviceName the name of the service to retrieve bills for
     * @param status the status of the bills to retrieve
     * @param sortBy the field to sort the bills by
     * @param sortDirection the direction to sort the bills by
     * 
     * @return a response entity containing a list of bill response DTOs
     */
    @GetMapping("")
    public ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> getAllBills(
        @RequestParam(required = false) UUID customerId,
        @RequestParam(required = false) String serviceName,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) String sortBy,
        @RequestParam(required = false) String sortDirection

    ) {
        var baseResponseDTO = new BaseResponseDTO<List<BillResponseDTO>>();

        List<BillResponseDTO> bills = billService.getBill(serviceName, status, customerId, sortBy, sortDirection);

        if (bills == null || bills.isEmpty()) {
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

    /**
     * Retrieves all bills for a given service name, customer ID, and status.
     * 
     * @param serviceName the name of the service to retrieve bills for
     * @param customerId the id of the customer to retrieve bills for
     * @param status the status of the bills to retrieve
     * 
     * @return a response entity containing a list of bill response DTOs
     */
    @GetMapping("{serviceName}")
    public ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> getServiceBills(
        @PathVariable String serviceName,
        @RequestParam(required = false) UUID customerId,
        @RequestParam(required = false) Integer status

    ) {
        var baseResponseDTO = new BaseResponseDTO<List<BillResponseDTO>>();

        List<BillResponseDTO> bills = billService.getBill(serviceName, status, customerId, null, null);

        if (bills == null || bills.isEmpty()) {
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

    /**
     * Retrieves all bills for the current customer based on the given status, sorted by, and sorted in the given direction.
     * 
     * @param status the status of the bills to retrieve
     * @param sortBy the field to sort by
     * @param sortDirection the direction to sort in
     * 
     * @return a response entity containing a list of bill response DTOs
     */
    @GetMapping("/customer")
    public ResponseEntity<BaseResponseDTO<List<BillResponseDTO>>> getCustomerBills(
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) String sortBy,
        @RequestParam(required = false) String sortDirection

    ) {
        var baseResponseDTO = new BaseResponseDTO<List<BillResponseDTO>>();

        List<BillResponseDTO> bills = billService.getBill(null, status, null, sortBy, sortDirection);

        if (bills == null || bills.isEmpty()) {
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


    /**
     * Creates a new bill for the current customer.
     * 
     * @param billRequestDTO the request DTO containing the bill's details
     * @param bindingResult the result of the validation of the request DTO
     * 
     * @return a response entity containing the created bill's details
     */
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

    /**
     * Retrieves the detail of a bill by its ID.
     * 
     * @param billId the ID of the bill to retrieve
     * 
     * @return a response entity containing the bill's details
     */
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

    /**
     * Pay a bill by its ID, and an optional coupon code.
     * 
     * @param billId the ID of the bill to pay
     * @param couponCode the coupon code to use when paying the bill
     * 
     * @return a response entity containing the bill's payment status
     */
    @PostMapping("{billId}/pay")
    public ResponseEntity<BaseResponseDTO<BillResponseDTO>> payBill(
        @PathVariable UUID billId,
        @RequestParam(required = false) String couponCode
    ) {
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

    /**
     * Update a bill by its ID.
     * 
     * @param billId the ID of the bill to update
     * @param updateBillDto the request DTO containing the bill's details to update
     * @param bindingResult the result of the validation of the request DTO
     * 
     * @return a response entity containing the bill's updated details
     */
    @PutMapping("update/{billId}")
    public ResponseEntity<BaseResponseDTO<BillResponseDTO>> updateBill(
        @PathVariable UUID billId, 
        @Valid @RequestBody UpdateBillDTO updateBillDto,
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

        BillResponseDTO updatedBill = billService.updateBill(billId, updateBillDto);

        if (updatedBill == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Bill with id " + billId + " not found");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        if (updatedBill.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage(updatedBill.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(updatedBill);
        baseResponseDTO.setMessage("Bill updated successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }
}
