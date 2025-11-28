package apap.ti._5.flight_2306165660_be.service.bill;

import java.util.List;
import java.util.UUID;

import apap.ti._5.flight_2306165660_be.dto.bill.request.AddBillDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.request.UpdateBillDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.response.BillResponseDTO;

public interface BillService {
    BillResponseDTO createBill(AddBillDTO addBillDTO);

    BillResponseDTO updateBill(UUID billId, UpdateBillDTO updateBillDTO);

    List<BillResponseDTO> getAllUnpaidBills();

    List<BillResponseDTO> getAllBills();

    List<BillResponseDTO> getBillByServiceName(String serviceName, Integer status, UUID customerId, String sortBy, String sortDirection);

    List<BillResponseDTO> getBillsByCustomerId(UUID customerId, Integer status, String sortBy, String sortDirection);

    BillResponseDTO getDetailBills(UUID billId);

    BillResponseDTO payBill(UUID billId, String couponCode);
}
