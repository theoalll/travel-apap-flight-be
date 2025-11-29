package apap.ti._5.flight_2306165660_be.service.bill;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;

import apap.ti._5.flight_2306165660_be.dto.bill.external.response.CouponDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.request.AddBillDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.request.UpdateBillDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.response.BillResponseDTO;
import apap.ti._5.flight_2306165660_be.model.bill.Bill;
import apap.ti._5.flight_2306165660_be.repository.bill.BillRepository;
import apap.ti._5.flight_2306165660_be.security.jwt.JwtToAuthPrincipalConverter;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class BillServiceImplementation implements BillService {
    private BillRepository billRepository;
    private ExternalApiService_Bill externalApiService;
    private JwtToAuthPrincipalConverter jwtToAuthPrincipalConverter;

    /**
     * Creates a new bill for the current customer.
     * 
     * @param addBillDTO the request DTO containing the bill's details
     * 
     * @return a response entity containing the created bill's details
     */
    public BillResponseDTO createBill(AddBillDTO addBillDTO){
        // cek service name
        String serviceName = addBillDTO.getServiceName();
        String[] validServiceNames = {"Flight", "Accommodation", "VehicleRental", "Insurance", "TourPackage"};
        if (!java.util.Arrays.asList(validServiceNames).contains(serviceName)) {
            return BillResponseDTO.builder().message("Invalid service name: " + serviceName).build();
        }

        Bill bill = Bill.builder()
            .id(UUID.randomUUID())
            .customerId(addBillDTO.getCustomerId())
            .serviceName(addBillDTO.getServiceName())
            .serviceReferenceId(addBillDTO.getServiceReferenceId())
            .description(addBillDTO.getDescription())
            .amount(addBillDTO.getAmount())
            .status(0)
            .build();

        if (bill == null) {
            return BillResponseDTO.builder().message("Failed to create bill").build();
        }

        bill = billRepository.save(bill);

        System.out.println("=================");
        System.out.println("Creating bill with service " + bill.getServiceName());

        return convertToBillResponseDTO(bill, "Bill created successfully");
    }

    /**
     * Updates a bill by its ID.
     * 
     * @param billId the ID of the bill to update
     * @param updateBillDTO the request DTO containing the bill's details to update
     * 
     * @return a response entity containing the bill's updated details
     */
    public BillResponseDTO updateBill(UUID billId, UpdateBillDTO updateBillDTO){
        Bill bill = billRepository.findById(billId).orElse(null);
        
        // cek bill ada atau tidak
        if (bill == null) {
            return null;
        }

        // cek status bill
        if (bill.getStatus() == 1) {
            return BillResponseDTO.builder().message("Cannot update paid bill with id " + billId).build();
        }

        // cek service name
        String serviceName = updateBillDTO.getServiceName();
        String[] validServiceNames = {"Flight", "Accommodation", "VehicleRental", "Insurance", "TourPackage"};
        if (!java.util.Arrays.asList(validServiceNames).contains(serviceName)) {
            return BillResponseDTO.builder().message("Invalid service name: " + serviceName).build();
        }

        Bill updatedBill = bill.toBuilder()
            .customerId(updateBillDTO.getCustomerId())
            .serviceName(updateBillDTO.getServiceName())
            .serviceReferenceId(updateBillDTO.getServiceReferenceId())
            .amount(updateBillDTO.getAmount())
            .updatedDate(LocalDateTime.now())
            .build();

        if (updatedBill == null) {
            return BillResponseDTO.builder().message("Failed to update bill").build();
        }

        updatedBill = billRepository.save(updatedBill);

        return convertToBillResponseDTO(updatedBill, "Bill updated successfully");
    }

    /**
     * Retrieves all unpaid bills.
     * 
     * @return a list of bill response DTOs
     */
    public List<BillResponseDTO> getAllUnpaidBills(){
        List<Bill> bills = billRepository.findByStatus(0);
        List<BillResponseDTO> billDtos = new ArrayList<>();
        for (Bill bill : bills) {
            billDtos.add(convertToBillResponseDTO(bill));
        }
        return billDtos;
    }

    /**
     * Retrieves all bills.
     * 
     * @return a list of bill response DTOs
     */
    public List<BillResponseDTO> getAllBills(){
        List<Bill> bills = billRepository.findAll();
        List<BillResponseDTO> billDtos = new ArrayList<>();
        for (Bill bill : bills) {
            billDtos.add(convertToBillResponseDTO(bill));
        }
        return billDtos;
    }

    /**
     * Retrieves all bills based on the given parameters.
     * 
     * The method checks the user's role and only returns bills that the user is authorized to access.
     * 
     * @param serviceName the name of the service to retrieve bills for
     * @param status the status of the bills to retrieve
     * @param customerId the id of the customer to retrieve bills for
     * @param sortBy the field to sort the bills by
     * @param sortDirection the direction to sort the bills by
     * 
     * @return a list of bill response DTOs
     */
    public List<BillResponseDTO> getBill(String serviceName, Integer status, UUID customerId, String sortBy, String sortDirection) {
        List<Bill> bills = billRepository.findAllByFilter(customerId, serviceName, status);
        List<BillResponseDTO> billDtos = new ArrayList<>();
        for (Bill bill : bills) {
            billDtos.add(convertToBillResponseDTO(bill));
        }

        String userRole = jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getRole();

        System.out.println(customerId);

        switch(userRole) {
            case "CUSTOMER":
                return getBillsByCustomerId(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getUserId(), status, sortBy, sortDirection);
            case "FLIGHT_AIRLINE":
                if (!serviceName.equals("Flight")) {
                    return null;
                }
                break;
            case "ACCOMODATION_OWNER":
                if (!serviceName.equals("Accommodation")) {
                    return null;
                }
                break;
            case "RENTAL_VENDOR":
                if (!serviceName.equals("VehicleRental")) {
                    return null;
                }
                break;
            case "INSURANCE_PROVIDER":
                if (!serviceName.equals("Insurance")) {
                    return null;
                }
                break;
            case "TOUR_PACKAGE_VENDOR":
                if (!serviceName.equals("TourPackage")) {
                    return null;
                }
                break;
            case "SUPERADMIN":
                // SUPERADMzIN can access all bills
                break;
            default:
                return null;
        }

        return billDtos;
    }

        /**
         * Retrieves all bills for a given customer ID, status, sorted by, and sorted in the given direction.
         * 
         * @param customerId the id of the customer to retrieve bills for
         * @param status the status of the bills to retrieve
         * @param sortBy the field to sort the bills by
         * @param sortDirection the direction to sort the bills by
         * 
         * @return a list of bill response DTOs
         */
    @Override
    public List<BillResponseDTO> getBillsByCustomerId(UUID customerId, Integer status, String sortBy, String sortDirection) {
        String sortField = (sortBy == null || sortBy.isEmpty()) ? "createdDate" : sortBy;

        Sort.Direction direction = (sortDirection != null && sortDirection.equalsIgnoreCase("asc")) 
                                    ? Sort.Direction.ASC 
                                    : Sort.Direction.DESC;

        Sort sort = Sort.by(direction, sortField);

        List<Bill> bills = billRepository.findByCustomerIdAndStatus(customerId, status, sort);

        List<BillResponseDTO> billDtos = new ArrayList<>();
        for (Bill bill : bills) {
            billDtos.add(convertToBillResponseDTO(bill));
        }
        return billDtos;
    }

    /**
     * Retrieves the detail of a bill by its ID.
     * 
     * Only the authenticated user and the service provider of the bill can access the bill's details.
     * 
     * @param billId the ID of the bill to retrieve
     * @return a response entity containing the bill's details
     */
    public BillResponseDTO getDetailBills(UUID billId){
        Bill bill = billRepository.findById(billId).orElse(null);

        if (bill == null) {
            return BillResponseDTO.builder().message("Bill with id " + billId + " not found").build();
        }

        String userRole = jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getRole();
        String serviceName = bill.getServiceName();

        switch(userRole) {
            case "CUSTOMER":
                UUID customerId = jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getUserId();
                if (!bill.getCustomerId().equals(customerId)) {
                    return BillResponseDTO.builder().message("Unauthorized: Bill does not belong to the authenticated customer").build();
                }
                break;
            case "FLIGHT_AIRLINE":
                if (!serviceName.equals("Flight")) {
                    return BillResponseDTO.builder().message("Unauthorized: Bill does not belong to the authenticated service provider").build();
                }
                break;
            case "ACCOMODATION_OWNER":
                if (!serviceName.equals("Accommodation")) {
                    return BillResponseDTO.builder().message("Unauthorized: Bill does not belong to the authenticated service provider").build();
                }
                break;
            case "RENTAL_VENDOR":
                if (!serviceName.equals("VehicleRental")) {
                    return BillResponseDTO.builder().message("Unauthorized: Bill does not belong to the authenticated service provider").build();
                }
                break;
            case "INSURANCE_PROVIDER":
                if (!serviceName.equals("Insurance")) {
                    return BillResponseDTO.builder().message("Unauthorized: Bill does not belong to the authenticated service provider").build();
                }
                break;
            case "TOUR_PACKAGE_VENDOR":
                if (!serviceName.equals("TourPackage")) {
                    return BillResponseDTO.builder().message("Unauthorized: Bill does not belong to the authenticated service provider").build();
                }
                break;
            case "SUPERADMIN":
                // SUPERADMIN can access all bills
                break;
            default:
                return BillResponseDTO.builder().message("Unauthorized: Role " + userRole + " cannot access bill details").build();
        }

        return convertToBillResponseDTO(bill);
    }

    /**
     * Pays a bill by its ID, and an optional coupon code.
     * 
     * @param billId the ID of the bill to pay
     * @param couponCode the coupon code to use when paying the bill
     * 
     * @return a response entity containing the bill's payment status
     */
    public BillResponseDTO payBill(UUID billId, String couponCode){
        UUID customerId = jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getUserId();

        if (customerId == null) {
            return BillResponseDTO.builder().message("Unauthorized: Customer ID not found in JWT token").build();
        }

        Long saldo = externalApiService.getCustomerSaldo(customerId);
        if (saldo == null || saldo < 0) {
            return BillResponseDTO.builder().message("Failed to retrieve customer saldo").build();
        }

        Bill bill = billRepository.findById(billId).orElse(null);
        if (bill == null) {
            return BillResponseDTO.builder().message("Bill with id " + billId + " not found").build();
        }
        if (bill.getStatus() == 1) {
            return convertToBillResponseDTO(bill, "Bill with id " + billId + " is already paid");
        }

        // cek apakah ordered plan sudah expired
        if (bill.getServiceName().equals("Insurance")) {
            String policyId = bill.getServiceReferenceId();
            var orderedPlanDetail = externalApiService.getPolicy(policyId);

            if (orderedPlanDetail.getId() == null) {
                return BillResponseDTO.builder().message(orderedPlanDetail.getMessage()).build();
            }
            if (orderedPlanDetail.getStatus().equals("EXPIRED")) {
                return BillResponseDTO.builder().message("Ordered plan with id " + policyId + " is already expired").build();
            }
        }

        if (!bill.getCustomerId().equals(customerId)) {
            return BillResponseDTO.builder().message("Unauthorized: Bill does not belong to the authenticated customer").build();
        }

        Long harga = bill.getAmount();

        if (couponCode != null && !couponCode.isEmpty()) {
            CouponDTO couponDTO = externalApiService.getPromoFromCoupons(couponCode);

            if (couponDTO.getName() == null) {
                return BillResponseDTO.builder().message("Error while using coupon: " + couponDTO.getMessage()).build();
            }

            int percentOff = couponDTO.getPercentOff();

            if (percentOff < 0) {
                return BillResponseDTO.builder().message("Failed to retrieve coupon details").build();
            }
            Long discountAmount = bill.getAmount() * percentOff / 100;
            harga -= discountAmount;

            bill = bill.toBuilder()
                .amount(harga)
                .updatedDate(java.time.LocalDateTime.now())
                .build();

            if (bill == null) {
                return BillResponseDTO.builder().message("Failed to renew customer bill after using coupon").build();
            }

            billRepository.save(bill);
        }

        if (saldo < 0) {
            return BillResponseDTO.builder().message("Failed to retrieve customer saldo").build();
        }
        if (saldo < harga) {
            return BillResponseDTO.builder().message("User balance insufficient, please Top Up balance").build();
        }

        Long saldoAfter = externalApiService.deductCustomerSaldo(bill.getCustomerId(), (long) harga);
        if (saldoAfter == null || saldoAfter < 0) {
            return BillResponseDTO.builder().message("Failed to deduct customer saldo").build();
        }
        
        String callbackStatus = this.callbackPayment(billId, harga, bill.getServiceName());

        if (!callbackStatus.equals("success")) {
            return BillResponseDTO.builder().message("Failed to sent callback to service").build();
        } 

        bill = bill.toBuilder()
            .status(1)
            .paymentTimestamp(java.time.LocalDateTime.now())
            .build();

        if (bill == null) {
            return BillResponseDTO.builder().message("Failed to save bill after payment").build();
        }

        billRepository.save(bill);
        return convertToBillResponseDTO(billRepository.save(bill), "Bill paid successfully");
    }

        /**
         * Sends a callback to the service BE to update the payment status
         * 
         * @param billId the ID of the bill to send the callback for
         * @param amount the amount of the bill
         * @param serviceName the name of the service to send the callback to
         * @return the response status of the callback
         */
    private String callbackPayment(UUID billId, float amount, String serviceName) {
        Bill bill = billRepository.findById(billId).orElse(null);
        return externalApiService.callbackPaymentStatus(serviceName, bill.getServiceReferenceId());
    }

    private BillResponseDTO convertToBillResponseDTO (Bill bill) {
        return convertToBillResponseDTO(bill, "");
    }

    /**
     * Converts a Bill object to a BillResponseDTO object
     * 
     * @param bill the Bill object to convert
     * @param message the message to include in the BillResponseDTO object
     * 
     * @return the converted BillResponseDTO object
     */
    private BillResponseDTO convertToBillResponseDTO (Bill bill, String message) {
        if (bill == null) {
            return null;
        }

        BillResponseDTO billDto = BillResponseDTO.builder()
            .id(bill.getId())
            .customerId(bill.getCustomerId())
            .serviceName(bill.getServiceName())
            .serviceReferenceId(bill.getServiceReferenceId())
            .description(bill.getDescription())
            .amount(bill.getAmount())
            .status(bill.getStatus())
            .createdDate(bill.getCreatedDate())
            .updatedDate(bill.getUpdatedDate())
            .paymentTimestamp(bill.getPaymentTimestamp())
            .message(message)
            .build();
        return billDto;
    }
}
