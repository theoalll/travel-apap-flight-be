package apap.ti._5.flight_2306165660_be.service.bill;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.bill.request.AddBillDTO;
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

    public BillResponseDTO createBill(AddBillDTO addBillDTO){
        String serviceName = addBillDTO.getServiceName();

        // cek apakah tagihan exists
        switch (serviceName) {
            case "Flight":
                boolean flightBookingExists = externalApiService.getFlightBooking(addBillDTO.getServiceReferenceId());
                if (!flightBookingExists) {
                    return new BillResponseDTO().builder().message("Flight booking with id " + addBillDTO.getServiceReferenceId() + " not found").build();
                }
                break;
            case "Accommodation":
                
                break;
            case "Insurance":
                
                break;
            case "VehicleRental":
                
                break;
            case "TourPackage":
                
                break;
            default:
                return new BillResponseDTO().builder().message("Service name is not valid").build();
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
        bill = billRepository.save(bill);

        return convertToBillResponseDTO(bill, "Bill created successfully");
    }

    public List<BillResponseDTO> getAllUnpaidBills(){
        List<Bill> bills = billRepository.findByStatus(0);
        List<BillResponseDTO> billDtos = new ArrayList<>();
        for (Bill bill : bills) {
            billDtos.add(convertToBillResponseDTO(bill));
        }
        return billDtos;
    }

    public List<BillResponseDTO> getAllBills(){
        List<Bill> bills = billRepository.findAll();
        List<BillResponseDTO> billDtos = new ArrayList<>();
        for (Bill bill : bills) {
            billDtos.add(convertToBillResponseDTO(bill));
        }
        return billDtos;
    }

    public List<BillResponseDTO> getBillByServiceName(String serviceName){
        List<Bill> bills = billRepository.findByServiceNameIgnoreCase(serviceName);
        List<BillResponseDTO> billDtos = new ArrayList<>();
        for (Bill bill : bills) {
            billDtos.add(convertToBillResponseDTO(bill));
        }
        return billDtos;
    }

    public List<BillResponseDTO> getBillsByCustomerId(UUID customerId){
        List<Bill> bills = billRepository.findByCustomerId(customerId);
        List<BillResponseDTO> billDtos = new ArrayList<>();
        for (Bill bill : bills) {
            billDtos.add(convertToBillResponseDTO(bill));
        }
        return billDtos;
    }

    public BillResponseDTO getDetailBills(UUID billId){
        Bill bill = billRepository.findById(billId).orElse(null);
        return convertToBillResponseDTO(bill);
    }

    public BillResponseDTO payBill(UUID billId, String couponCode){
        Bill bill = billRepository.findById(billId).orElse(null);
        if (bill == null) {
            return new BillResponseDTO().builder().message("Bill with id " + billId + " not found").build();
        }
        if (bill.getStatus() == 1) {
            return convertToBillResponseDTO(bill, "Bill with id " + billId + " is already paid");
        }

        UUID customerId = jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getUserId();

        Long saldo = externalApiService.getCustomerSaldo(customerId);
        Long harga = bill.getAmount();

        if (couponCode != null && !couponCode.isEmpty()) {
            int percentOff = externalApiService.getPromoFromCoupons(couponCode);
            if (percentOff < 0) {
                return new BillResponseDTO().builder().message("Failed to retrieve coupon details").build();
            }
            Long discountAmount = bill.getAmount() * percentOff / 100;
            harga -= discountAmount;
        }

        if (saldo < 0) {
            return new BillResponseDTO().builder().message("Failed to retrieve customer saldo").build();
        }
        if (saldo < harga) {
            return new BillResponseDTO().builder().message("Insufficient saldo to pay the bill").build();
        }

        externalApiService.deductCustomerSaldo(bill.getCustomerId(), (long) harga);
        this.callbackPayment(billId, harga, bill.getServiceName());

        bill = bill.toBuilder()
            .status(1)
            .paymentTimestamp(java.time.LocalDateTime.now())
            .build();
        billRepository.save(bill);
        return convertToBillResponseDTO(billRepository.save(bill), "Bill paid successfully");
    }

    private void callbackPayment(UUID billId, float amount, String serviceName) {
        Bill bill = billRepository.findById(billId).orElse(null);
        externalApiService.callbackPaymentStatus(serviceName, bill.getServiceReferenceId());
    }

    private BillResponseDTO convertToBillResponseDTO (Bill bill) {
        return convertToBillResponseDTO(bill, "");
    }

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
